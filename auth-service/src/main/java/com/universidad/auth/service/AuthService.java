package com.universidad.auth.service;

import com.universidad.auth.dto.LoginResponse;
import com.universidad.auth.dto.UsuarioCreadoResponse;
import com.universidad.auth.dto.UsuarioRequest;
import com.universidad.auth.exception.AccesoDenegadoException;
import com.universidad.auth.exception.CredencialesInvalidasException;
import com.universidad.auth.repository.UsuarioRepository;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class AuthService {

    private static final String ADMIN = "ADMIN";
    private static final String ESTUDIANTE = "ESTUDIANTE";

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder codificador;
    private final SecretKey claveJwt;
    private final long expiracionSegundos;

    public AuthService(UsuarioRepository usuarioRepository,
                       BCryptPasswordEncoder codificador,
                       SecretKey claveJwt,
                       @Value("${jwt.expiracion-segundos}") long expiracionSegundos) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
        this.claveJwt = claveJwt;
        this.expiracionSegundos = expiracionSegundos;
    }

    public LoginResponse login(String username, String password) {
        Map<String, Object> usuario = usuarioRepository.obtenerPorUsername(username)
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));

        Object activo = usuario.get("activo");
        if (activo instanceof Boolean valor && !valor) {
            throw new CredencialesInvalidasException("El usuario está inactivo");
        }

        String hash = (String) usuario.get("password_hash");
        if (hash == null || !codificador.matches(password, hash)) {
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }

        String rol = (String) usuario.get("rol");
        Object datoUsuario = usuario.get("id");
        Long usuarioId = datoUsuario instanceof Number numero ? numero.longValue() : null;
        Object datoEstudiante = usuario.get("estudiante_id");
        Long estudianteId = datoEstudiante instanceof Number numero ? numero.longValue() : null;

        Instant ahora = Instant.now();
        Instant expira = ahora.plusSeconds(expiracionSegundos);
        String token = Jwts.builder()
                .subject(username)
                .claim("rol", rol)
                .claim("usuarioId", usuarioId)
                .claim("estudianteId", estudianteId)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expira))
                .signWith(claveJwt, Jwts.SIG.HS256)
                .compact();

        return new LoginResponse(token, "Bearer", expiracionSegundos, rol, estudianteId, username);
    }

    public UsuarioCreadoResponse crearPerfilEstudiante(UsuarioRequest solicitud, String rol) {
        if (!ADMIN.equalsIgnoreCase(rol == null ? "" : rol)) {
            throw new AccesoDenegadoException("Se requiere el rol ADMIN");
        }
        String username = solicitud.username().trim();
        String hash = codificador.encode(solicitud.password());
        Long id = usuarioRepository.crear(username, hash, ESTUDIANTE, solicitud.estudianteId());
        return new UsuarioCreadoResponse(id, username, ESTUDIANTE, solicitud.estudianteId());
    }
}
