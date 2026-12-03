const estado = {
  token: localStorage.getItem('jwt'),
  sesion: null,
  mapa: null,
  marcadores: [],
  marcadorUbicacion: null,
  mensajeTemporizador: null,
  actualizando: false,
  ultimaRecarga: 0
};

const $ = (selector) => document.querySelector(selector);

function escapar(valor) {
  return String(valor ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#039;');
}

function obtenerClaim(nombre) {
  try {
    const parte = estado.token?.split('.')[1];
    if (!parte) return null;
    const normalizada = parte.replaceAll('-', '+').replaceAll('_', '/');
    const relleno = normalizada.length % 4 ? '='.repeat(4 - normalizada.length % 4) : '';
    const bytes = Uint8Array.from(atob(normalizada + relleno), caracter => caracter.charCodeAt(0));
    return JSON.parse(new TextDecoder('utf-8').decode(bytes))[nombre] ?? null;
  } catch {
    return null;
  }
}

function cabeceras() {
  const resultante = { 'Content-Type': 'application/json' };
  if (estado.token) {
    resultante.Authorization = 'Bearer ' + estado.token.replace(/^Bearer\s+/i, '');
  }
  return resultante;
}

async function api(ruta, opciones = {}) {
  const respuesta = await fetch(ruta, {
    method: opciones.metodo || 'GET',
    headers: { ...cabeceras(), ...(opciones.cabeceras || {}) },
    body: opciones.cuerpo ? JSON.stringify(opciones.cuerpo) : undefined
  });
  const texto = await respuesta.text();
  let datos;
  try {
    datos = texto ? JSON.parse(texto) : {};
  } catch {
    datos = { detalle: texto || 'Respuesta no válida del servidor' };
  }
  if (!respuesta.ok) {
    console.warn('Error API', ruta, respuesta.status, datos);
    throw new Error(datos.detalle || datos.error || 'Error ' + respuesta.status);
  }
  return datos;
}

function mostrarMensaje(texto, tipo = 'info') {
  const elemento = $('#mensaje');
  clearTimeout(estado.mensajeTemporizador);
  elemento.className = 'alert alert-' + tipo + ' shadow-sm';
  elemento.textContent = texto;
  elemento.classList.remove('d-none');
  if (tipo === 'success' || tipo === 'info') {
    estado.mensajeTemporizador = setTimeout(() => elemento.classList.add('d-none'), 6000);
  }
}

function errorLogin(texto) {
  const elemento = $('#mensaje-login');
  elemento.textContent = texto;
  elemento.classList.remove('d-none');
}

async function ingresar(evento) {
  evento.preventDefault();
  try {
    const respuesta = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        username: $('#username').value.trim(),
        password: $('#password').value
      })
    });
    const texto = await respuesta.text();
    const datos = texto ? JSON.parse(texto) : {};
    if (!respuesta.ok) {
      throw new Error(datos.detalle || datos.error || 'Credenciales inválidas');
    }
    estado.token = datos.token;
    const rol = datos.rol || obtenerClaim('rol') || 'ESTUDIANTE';
    estado.sesion = {
      username: datos.username || obtenerClaim('sub') || 'Usuario',
      rol
    };
    localStorage.setItem('jwt', datos.token);
    localStorage.setItem('username', estado.sesion.username);
    localStorage.setItem('rol', rol);
    $('#mensaje-login').classList.add('d-none');
    iniciarAplicacion();
  } catch (error) {
    errorLogin(error.message);
  }
}

function iniciarAplicacion() {
  $('#login').classList.add('d-none');
  $('#app').classList.remove('d-none');
  $('#saludo-usuario').textContent = estado.sesion.username;
  $('#usuario').textContent = `${estado.sesion.username} · ${estado.sesion.rol}`;
  const insignia = $('#rol-usuario');
  insignia.textContent = estado.sesion.rol;
  insignia.className = 'badge ' + (estado.sesion.rol === 'ADMIN' ? 'bg-warning text-dark' : 'bg-info text-dark');
  const esAdmin = estado.sesion.rol === 'ADMIN';
  $('#panel-admin').classList.toggle('d-none', !esAdmin);
  if (esAdmin) {
    cargarAdmin();
  }
  iniciarMapa();
  cargarNotas();
  cargarAnuncios();
  cargarMapa();
  actualizarSelloTiempo();
}

function cerrarSesion(motivo) {
  ['jwt', 'username', 'rol'].forEach(clave => localStorage.removeItem(clave));
  estado.token = null;
  estado.sesion = null;
  $('#app').classList.add('d-none');
  $('#login').classList.remove('d-none');
  $('#username').value = '';
  $('#password').value = '';
  if (motivo) {
    errorLogin(motivo);
  }
}

async function cargarNotas() {
  if (estado.sesion?.rol === 'ADMIN') {
    $('#tabla-notas').innerHTML = '<tr><td colspan="3" class="text-muted">Las notas se gestionan en el panel administrativo.</td></tr>';
    return;
  }
  $('#tabla-notas').innerHTML = '<tr><td colspan="3"><span class="placeholder col-6"></span></td></tr>';
  try {
    const respuesta = await api('/api/academic/notas/mias');
    const filas = respuesta.datos || [];
    $('#tabla-notas').innerHTML = filas.length
      ? filas.map(nota => `
          <tr>
            <td>${escapar(nota.materia || nota.nombreMateria || '')}</td>
            <td><span class="badge bg-primary">${escapar(nota.nota ?? nota.valor ?? '')}</span></td>
            <td>${escapar(nota.fecha ?? nota.fechaRegistro ?? '')}</td>
          </tr>`).join('')
      : '<tr><td colspan="3" class="text-muted">No hay notas registradas.</td></tr>';
  } catch (error) {
    $('#tabla-notas').innerHTML = `<tr><td colspan="3" class="text-danger">${escapar(error.message)}</td></tr>`;
  }
}

async function cargarAnuncios() {
  $('#lista-anuncios').innerHTML = '<div class="placeholder-glow"><span class="placeholder col-8"></span><span class="placeholder col-5"></span></div>';
  try {
    const respuesta = await api('/api/announcements');
    const filas = respuesta.datos || [];
    $('#lista-anuncios').innerHTML = filas.length
      ? filas.map(anuncio => `
          <article class="anuncio">
            <h6 class="mb-1">${escapar(anuncio.titulo)}</h6>
            <div class="small text-muted mb-1">${escapar(anuncio.fechaPublicacion || '')}</div>
            <div>${escapar(anuncio.contenido)}</div>
          </article>`).join('')
      : '<p class="text-muted">No hay anuncios vigentes.</p>';
  } catch (error) {
    $('#lista-anuncios').innerHTML = `<p class="text-danger">${escapar(error.message)}</p>`;
  }
}

function iniciarMapa() {
  if (estado.mapa || typeof L === 'undefined') {
    return;
  }
  estado.mapa = L.map('mapa').setView([18.4861, -69.9312], 12);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
    maxZoom: 19
  }).addTo(estado.mapa);
}

async function cargarMapa() {
  if (!estado.mapa) {
    return;
  }
  try {
    const [recintos, aulas] = await Promise.all([
      api('/api/campus/recintos'),
      api('/api/campus/aulas')
    ]);
    estado.marcadores.forEach(marcador => estado.mapa.removeLayer(marcador));
    estado.marcadores = [];
    if (estado.marcadorUbicacion) {
      estado.mapa.removeLayer(estado.marcadorUbicacion);
      estado.marcadorUbicacion = null;
    }
    (recintos.datos || []).forEach(recinto => {
      estado.marcadores.push(
        L.marker([recinto.latitud, recinto.longitud])
          .bindPopup(`<strong>${escapar(recinto.nombre)}</strong><br>${escapar(recinto.ciudad || '')}`)
          .addTo(estado.mapa));
    });
    (aulas.datos || []).forEach(aula => {
      estado.marcadores.push(
        L.circleMarker([aula.latitud, aula.longitud], { radius: 4, color: '#0b3d6e', weight: 2 })
          .bindPopup(`${escapar(aula.codigo)} · ${escapar(aula.edificio || '')} · Piso ${escapar(aula.piso || '')}`)
          .addTo(estado.mapa));
    });
    if (estado.marcadores.length) {
      estado.mapa.fitBounds(estado.marcadores.map(marcador => marcador.getLatLng()), {
        padding: [35, 35],
        maxZoom: 15
      });
    }
  } catch (error) {
    mostrarMensaje('No se pudo cargar el mapa: ' + error.message, 'warning');
  }
}

function ubicarme() {
  if (!navigator.geolocation) {
    mostrarMensaje('El navegador no admite geolocalización.', 'warning');
    return;
  }
  if (!estado.mapa) {
    mostrarMensaje('El mapa no está disponible en este momento.', 'warning');
    return;
  }
  navigator.geolocation.getCurrentPosition(async posicion => {
    const lat = posicion.coords.latitude;
    const lng = posicion.coords.longitude;
    if (estado.marcadorUbicacion) {
      estado.mapa.removeLayer(estado.marcadorUbicacion);
    }
    estado.marcadorUbicacion = L.circleMarker([lat, lng], {
      radius: 7,
      color: '#c2410c',
      fillColor: '#c2410c'
    }).bindPopup('Tu ubicación').addTo(estado.mapa);
    try {
      const cercano = await api(`/api/campus/recintos/cercano?lat=${lat}&lng=${lng}`);
      $('#recinto-cercano').textContent =
        `Recinto más cercano: ${cercano.nombre} (${cercano.distanciaKm ?? cercano.distancia_km ?? '?'} km)`;
      estado.mapa.setView([cercano.latitud, cercano.longitud], 15);
    } catch (error) {
      $('#recinto-cercano').textContent = 'No se pudo determinar el recinto más cercano.';
    }
  }, () => mostrarMensaje('No se obtuvo permiso de ubicación.', 'warning'));
}

async function cargarAdmin() {
  await Promise.all([
    cargarAnunciosAdmin(),
    cargarEstudiantesAdmin(),
    cargarInscripcionesAdmin(),
    cargarAulasAdmin(),
    cargarConocimientoAdmin()
  ]);
}

function etiqueta(texto, clase) {
  return `<span class="badge ${clase}">${escapar(texto)}</span>`;
}

async function cargarAnunciosAdmin() {
  try {
    const respuesta = await api('/api/announcements/todos');
    $('#lista-anuncios-admin').innerHTML = tablaSimple(respuesta.datos || [],
      anuncio => [
        escapar(anuncio.id),
        escapar(anuncio.titulo),
        etiqueta(anuncio.vigente ? 'Vigente' : 'Inactivo', anuncio.vigente ? 'bg-success' : 'bg-secondary')
      ], 'anuncio', ['ID', 'Título', 'Estado']);
  } catch (error) {
    $('#lista-anuncios-admin').innerHTML = escapeError(error);
  }
}

async function cargarEstudiantesAdmin() {
  try {
    const respuesta = await api('/api/academic/estudiantes');
    $('#lista-estudiantes-admin').innerHTML = tablaBasica(respuesta.datos || [],
      estudiante => [
        escapar(estudiante.id),
        escapar(estudiante.matricula),
        `${escapar(estudiante.nombre)} ${escapar(estudiante.apellido)}`,
        escapar(estudiante.correo),
        etiqueta(estudiante.activo ? 'Activo' : 'Inactivo', estudiante.activo ? 'bg-success' : 'bg-secondary')
      ], ['ID', 'Matrícula', 'Estudiante', 'Correo', 'Estado']);
  } catch (error) {
    $('#lista-estudiantes-admin').innerHTML = escapeError(error);
  }
}

async function cargarInscripcionesAdmin() {
  try {
    const respuesta = await api('/api/academic/inscripciones');
    const filas = respuesta.datos || [];
    if (!filas.length) {
      $('#lista-inscripciones-admin').innerHTML = '<p class="text-muted">Sin inscripciones.</p>';
      return;
    }
    $('#lista-inscripciones-admin').innerHTML = `<div class="table-responsive">
      <table class="table table-sm table-hover align-middle mb-0">
        <thead class="table-light"><tr>
          <th>ID</th><th>Estudiante</th><th>Materia</th><th>Periodo</th><th>Estado</th><th class="text-end">Acciones</th>
        </tr></thead>
        <tbody>${filas.map(inscripcion => `
          <tr>
            <td>${escapar(inscripcion.id)}</td>
            <td>${escapar(inscripcion.estudiante)}</td>
            <td>${escapar(inscripcion.materia)}</td>
            <td>${escapar(inscripcion.periodo)}</td>
            <td>${etiqueta(inscripcion.estado, inscripcion.estado === 'ACTIVA' ? 'bg-success' : inscripcion.estado === 'RETIRADA' ? 'bg-secondary' : 'bg-primary')}</td>
            <td class="text-end">${inscripcion.estado === 'RETIRADA'
              ? '<span class="text-muted small">Retirada</span>'
              : `<button class="btn btn-outline-warning btn-sm" data-retirar="${escapar(inscripcion.id)}">Retirar</button>`}</td>
          </tr>`).join('')}</tbody>
      </table></div>`;
  } catch (error) {
    $('#lista-inscripciones-admin').innerHTML = escapeError(error);
  }
}

async function cargarAulasAdmin() {
  try {
    const respuesta = await api('/api/campus/aulas');
    $('#lista-aulas-admin').innerHTML = tablaSimple(respuesta.datos || [],
      aula => [
        escapar(aula.id),
        escapar(aula.codigo),
        escapar(aula.edificio),
        escapar(aula.piso),
        escapar(aula.capacidad)
      ], 'aula', ['ID', 'Código', 'Edificio', 'Piso', 'Capacidad']);
  } catch (error) {
    $('#lista-aulas-admin').innerHTML = escapeError(error);
  }
}

async function cargarConocimientoAdmin() {
  try {
    const respuesta = await api('/api/assistant/conocimiento');
    $('#lista-conocimiento-admin').innerHTML = tablaSimple(respuesta.datos || [],
      item => [
        escapar(item.id),
        escapar(item.categoria),
        escapar(item.pregunta),
        etiqueta(item.activa ? 'Activa' : 'Inactiva', item.activa ? 'bg-success' : 'bg-secondary')
      ], 'conocimiento', ['ID', 'Categoría', 'Pregunta', 'Estado']);
  } catch (error) {
    $('#lista-conocimiento-admin').innerHTML = escapeError(error);
  }
}

function escapeError(error) {
  return `<p class="text-danger">${escapar(error.message)}</p>`;
}

function tablaSimple(filas, columnas, prefijo, encabezados) {
  if (!filas.length) {
    return '<p class="text-muted">Sin registros.</p>';
  }
  return `<div class="table-responsive"><table class="table table-sm table-hover align-middle mb-0">
    <thead class="table-light"><tr>
      ${encabezados.map(titulo => `<th>${escapar(titulo)}</th>`).join('')}
      <th class="text-end">Acciones</th>
    </tr></thead>
    <tbody>${filas.map(fila => `
      <tr>
        ${columnas(fila).map(valor => `<td>${valor}</td>`).join('')}
        <td class="text-end"><div class="btn-group btn-group-sm" role="group">
          <button class="btn btn-outline-primary" data-editar="${prefijo}" data-id="${escapar(fila.id)}" aria-label="Editar ${prefijo} ${escapar(fila.id)}">Editar</button>
          <button class="btn btn-outline-danger" data-eliminar="${prefijo}" data-id="${escapar(fila.id)}" aria-label="Eliminar ${prefijo} ${escapar(fila.id)}">Eliminar</button>
        </div></td>
      </tr>`).join('')}</tbody>
  </table></div>`;
}

function tablaBasica(filas, columnas, encabezados) {
  if (!filas.length) {
    return '<p class="text-muted">Sin registros.</p>';
  }
  return `<div class="table-responsive"><table class="table table-sm table-hover align-middle mb-0">
    <thead class="table-light"><tr>
      ${encabezados.map(titulo => `<th>${escapar(titulo)}</th>`).join('')}
    </tr></thead>
    <tbody>${filas.map(fila => `
      <tr>
        ${columnas(fila).map(valor => `<td>${valor}</td>`).join('')}
      </tr>`).join('')}</tbody>
  </table></div>`;
}

function marcarEdicion(prefijo, id) {
  const aviso = $(`#estado-${prefijo}`);
  aviso.textContent = `Editando registro #${id}. Guarde para aplicar los cambios.`;
  aviso.classList.remove('d-none');
  $(`#btn-guardar-${prefijo}`).textContent = 'Actualizar';
}

function limpiarFormulario(prefijo) {
  document.querySelectorAll(`#form-${prefijo} input:not([type="hidden"])`).forEach(input => input.value = '');
  document.querySelectorAll(`#form-${prefijo} input[type="hidden"]`).forEach(input => input.value = '');
  if (prefijo === 'anuncio') {
    $('#anuncio-vigente').checked = true;
  }
  $(`#estado-${prefijo}`).classList.add('d-none');
  $(`#btn-guardar-${prefijo}`).textContent = 'Guardar';
}

async function guardarAnuncio(evento) {
  evento.preventDefault();
  const id = $('#anuncio-id').value;
  const cuerpo = {
    titulo: $('#anuncio-titulo').value.trim(),
    contenido: $('#anuncio-contenido').value.trim(),
    vigente: $('#anuncio-vigente').checked
  };
  const recintoId = $('#anuncio-recinto-original').value;
  if (recintoId) {
    cuerpo.recintoId = Number(recintoId);
  }
  const fecha = $('#anuncio-fecha-original').value;
  if (fecha) {
    cuerpo.fechaPublicacion = fecha;
  }
  try {
    await api(id ? `/api/announcements/${id}` : '/api/announcements',
      { metodo: id ? 'PUT' : 'POST', cuerpo });
    limpiarFormulario('anuncio');
    await Promise.all([cargarAnuncios(), cargarAnunciosAdmin()]);
    mostrarMensaje(id ? 'Anuncio actualizado.' : 'Anuncio creado.', 'success');
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function guardarAula(evento) {
  evento.preventDefault();
  const id = $('#aula-id').value;
  const cuerpo = {
    recintoId: Number($('#aula-recinto').value),
    codigo: $('#aula-codigo').value.trim(),
    edificio: $('#aula-edificio').value.trim(),
    piso: Number($('#aula-piso').value),
    capacidad: Number($('#aula-capacidad').value),
    latitud: Number($('#aula-lat').value),
    longitud: Number($('#aula-lng').value),
    activa: $('#aula-activa-original').value !== 'false'
  };
  try {
    await api(id ? `/api/campus/aulas/${id}` : '/api/campus/aulas',
      { metodo: id ? 'PUT' : 'POST', cuerpo });
    limpiarFormulario('aula');
    await Promise.all([cargarAulasAdmin(), cargarMapa()]);
    mostrarMensaje(id ? 'Aula actualizada.' : 'Aula creada.', 'success');
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function guardarConocimiento(evento) {
  evento.preventDefault();
  const id = $('#conocimiento-id').value;
  const cuerpo = {
    categoria: $('#conocimiento-categoria').value.trim(),
    pregunta: $('#conocimiento-pregunta').value.trim(),
    respuesta: $('#conocimiento-respuesta').value.trim(),
    palabrasClave: $('#conocimiento-palabras').value.trim(),
    activa: $('#conocimiento-activa-original').value !== 'false'
  };
  try {
    await api(id ? `/api/assistant/conocimiento/${id}` : '/api/assistant/conocimiento',
      { metodo: id ? 'PUT' : 'POST', cuerpo });
    limpiarFormulario('conocimiento');
    await cargarConocimientoAdmin();
    mostrarMensaje(id ? 'Conocimiento actualizado.' : 'Conocimiento creado.', 'success');
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function guardarEstudiante(evento) {
  evento.preventDefault();
  const cuerpo = {
    matricula: $('#estudiante-matricula').value.trim(),
    nombre: $('#estudiante-nombre').value.trim(),
    apellido: $('#estudiante-apellido').value.trim(),
    correo: $('#estudiante-correo').value.trim(),
    username: $('#estudiante-usuario').value.trim(),
    password: $('#estudiante-password').value
  };
  try {
    await api('/api/academic/estudiantes/perfil', { metodo: 'POST', cuerpo });
    limpiarFormulario('estudiante');
    await Promise.all([cargarEstudiantesAdmin(), cargarInscripcionesAdmin()]);
    mostrarMensaje('Perfil de estudiante creado.', 'success');
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function retirarInscripcion(id) {
  if (!confirm('¿Retirar esta materia del estudiante? Se conservará el historial.')) {
    return;
  }
  try {
    await api(`/api/academic/inscripciones/${id}/retirar`, { metodo: 'PUT' });
    await cargarInscripcionesAdmin();
    mostrarMensaje('Materia retirada.', 'success');
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function editarRegistro(tipo, id) {
  try {
    if (tipo === 'anuncio') {
      const dato = await api(`/api/announcements/${id}`);
      $('#anuncio-id').value = id;
      $('#anuncio-vigente').checked = dato.vigente !== false;
      $('#anuncio-recinto-original').value = dato.recintoId ?? '';
      $('#anuncio-fecha-original').value = dato.fechaPublicacion ?? '';
      $('#anuncio-titulo').value = dato.titulo || '';
      $('#anuncio-contenido').value = dato.contenido || '';
    } else if (tipo === 'aula') {
      const dato = await api(`/api/campus/aulas/${id}`);
      $('#aula-id').value = id;
      $('#aula-activa-original').value = String(dato.activa ?? true);
      $('#aula-recinto').value = dato.recintoId || '';
      $('#aula-codigo').value = dato.codigo || '';
      $('#aula-edificio').value = dato.edificio || '';
      $('#aula-piso').value = dato.piso || '';
      $('#aula-capacidad').value = dato.capacidad || '';
      $('#aula-lat').value = dato.latitud || '';
      $('#aula-lng').value = dato.longitud || '';
    } else {
      const datos = await api('/api/assistant/conocimiento');
      const dato = (datos.datos || []).find(item => item.id === Number(id)) || {};
      $('#conocimiento-id').value = id;
      $('#conocimiento-activa-original').value = String(dato.activa ?? true);
      $('#conocimiento-categoria').value = dato.categoria || '';
      $('#conocimiento-pregunta').value = dato.pregunta || '';
      $('#conocimiento-respuesta').value = dato.respuesta || '';
      $('#conocimiento-palabras').value = dato.palabrasClave || '';
    }
    marcarEdicion(tipo, id);
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function eliminarRegistro(tipo, id) {
  const rutas = {
    anuncio: `/api/announcements/${id}`,
    aula: `/api/campus/aulas/${id}`,
    conocimiento: `/api/assistant/conocimiento/${id}`
  };
  try {
    await api(rutas[tipo], { metodo: 'DELETE' });
    await cargarAdmin();
    await cargarAnuncios();
    await cargarMapa();
    mostrarMensaje('Registro eliminado.', 'success');
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

function agregarBurbuja(texto, clase) {
  const burbuja = document.createElement('div');
  burbuja.className = 'burbuja ' + clase;
  burbuja.textContent = texto;
  $('#chat-mensajes').appendChild(burbuja);
  $('#chat-mensajes').scrollTop = $('#chat-mensajes').scrollHeight;
}

async function enviarPregunta(evento) {
  evento.preventDefault();
  const pregunta = $('#chat-input').value.trim();
  if (!pregunta) {
    return;
  }
  const boton = $('#form-chat button[type="submit"]');
  agregarBurbuja(pregunta, 'burbuja-usuario');
  $('#chat-input').value = '';
  agregarBurbuja('Pensando...', 'burbuja-asistente');
  const pensando = $('#chat-mensajes').lastElementChild;
  boton.disabled = true;
  try {
    const respuesta = await api('/api/assistant/preguntar', {
      metodo: 'POST',
      cuerpo: { pregunta }
    });
    pensando.textContent = `${respuesta.respuesta}\n(${respuesta.intencion} · ${respuesta.fuente})`;
  } catch (error) {
    pensando.textContent = 'No pude responder en este momento. ' + error.message;
  } finally {
    boton.disabled = false;
  }
}

function actualizarSelloTiempo() {
  estado.ultimaRecarga = Date.now();
  $('#ultima-actualizacion').textContent = 'Actualizado: ' +
    new Intl.DateTimeFormat('es', { hour: '2-digit', minute: '2-digit', second: '2-digit' }).format(new Date());
}

async function recargarTodo() {
  if (!estado.token || estado.actualizando) {
    return;
  }
  estado.actualizando = true;
  $('#btn-recargar-todo').disabled = true;
  try {
    const tareas = [cargarNotas(), cargarAnuncios(), cargarMapa()];
    if (estado.sesion?.rol === 'ADMIN') {
      tareas.push(cargarAdmin());
    }
    await Promise.all(tareas);
    actualizarSelloTiempo();
    mostrarMensaje('Datos actualizados.', 'success');
  } finally {
    estado.actualizando = false;
    $('#btn-recargar-todo').disabled = false;
  }
}

document.addEventListener('DOMContentLoaded', () => {
  $('#form-login').addEventListener('submit', ingresar);
  $('#btn-logout').addEventListener('click', () => cerrarSesion());
  $('#btn-recargar-notas').addEventListener('click', () => cargarNotas().then(actualizarSelloTiempo));
  $('#btn-recargar-anuncios').addEventListener('click', () => cargarAnuncios().then(actualizarSelloTiempo));
  $('#btn-recargar-todo').addEventListener('click', recargarTodo);
  $('#btn-ubicarme').addEventListener('click', ubicarme);
  $('#form-anuncio').addEventListener('submit', guardarAnuncio);
  $('#form-estudiante').addEventListener('submit', guardarEstudiante);
  $('#form-aula').addEventListener('submit', guardarAula);
  $('#form-conocimiento').addEventListener('submit', guardarConocimiento);
  $('#form-chat').addEventListener('submit', enviarPregunta);
  $('#btn-chat').addEventListener('click', () => $('#chat-panel').classList.remove('d-none'));
  $('#btn-cerrar-chat').addEventListener('click', () => $('#chat-panel').classList.add('d-none'));

  document.addEventListener('click', evento => {
    const editar = evento.target.closest('[data-editar]');
    const eliminar = evento.target.closest('[data-eliminar]');
    const retirar = evento.target.closest('[data-retirar]');
    if (editar) {
      editarRegistro(editar.dataset.editar, Number(editar.dataset.id));
    }
    if (eliminar && confirm('¿Eliminar el registro seleccionado?')) {
      eliminarRegistro(eliminar.dataset.eliminar, Number(eliminar.dataset.id));
    }
    if (retirar) {
      retirarInscripcion(Number(retirar.dataset.retirar));
    }
  });

  document.addEventListener('visibilitychange', () => {
    if (!document.hidden && estado.token && Date.now() - estado.ultimaRecarga > 15000) {
      recargarTodo();
    }
  });
  window.addEventListener('focus', () => {
    if (estado.token && Date.now() - estado.ultimaRecarga > 15000) {
      recargarTodo();
    }
  });
  window.addEventListener('pageshow', () => {
    if (estado.token) {
      recargarTodo();
    }
  });

  if (estado.token) {
    fetch('/api/announcements', { headers: cabeceras() })
      .then(respuesta => {
        if (!respuesta.ok) {
          throw new Error('Sesión expirada');
        }
        return respuesta.json();
      })
      .then(() => {
        const rol = obtenerClaim('rol') || localStorage.getItem('rol') || 'ESTUDIANTE';
        estado.sesion = {
          username: obtenerClaim('sub') || localStorage.getItem('username') || 'Usuario',
          rol
        };
        localStorage.setItem('rol', rol);
        localStorage.setItem('username', estado.sesion.username);
        iniciarAplicacion();
      })
      .catch(() => cerrarSesion('Sesión expirada. Ingrese nuevamente.'));
  }
});
