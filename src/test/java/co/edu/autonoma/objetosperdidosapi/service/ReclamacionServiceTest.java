package co.edu.autonoma.objetosperdidosapi.service;

import co.edu.autonoma.objetosperdidosapi.dto.CrearReclamacionRequest;
import co.edu.autonoma.objetosperdidosapi.dto.ReclamacionResponse;
import co.edu.autonoma.objetosperdidosapi.entity.HallazgoEntity;
import co.edu.autonoma.objetosperdidosapi.entity.ReclamacionEntity;
import co.edu.autonoma.objetosperdidosapi.entity.UsuarioEntity;
import co.edu.autonoma.objetosperdidosapi.enums.EstadoHallazgo;
import co.edu.autonoma.objetosperdidosapi.enums.EstadoReclamacion;
import co.edu.autonoma.objetosperdidosapi.enums.RolUsuario;
import co.edu.autonoma.objetosperdidosapi.repository.DecisionReclamacionRepository;
import co.edu.autonoma.objetosperdidosapi.repository.HallazgoRepository;
import co.edu.autonoma.objetosperdidosapi.repository.ReclamacionRepository;
import co.edu.autonoma.objetosperdidosapi.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReclamacionServiceTest {
    @Mock private ReclamacionRepository reclamacionRepository;
    @Mock private HallazgoRepository hallazgoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private DecisionReclamacionRepository decisionReclamacionRepository;
    @Mock private HallazgoEntity hallazgo;
    @Mock private UsuarioEntity usuario;
    @InjectMocks private ReclamacionService service;

    @Test
    void buscar_existente_devuelveReclamacion() {
        // Arrange
        ReclamacionEntity reclamacion = new ReclamacionEntity(hallazgo, usuario, "Mi llavero");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuario.isActivo()).thenReturn(true);
        when(usuario.getId()).thenReturn(1L);
        when(hallazgo.getId()).thenReturn(9L);
        when(reclamacionRepository.findById(3L)).thenReturn(Optional.of(reclamacion));

        // Act
        Optional<ReclamacionResponse> respuesta = service.buscar(3L, 1L);

        // Assert
        assertThat(respuesta).isPresent();
        assertThat(respuesta.orElseThrow().hallazgoId()).isEqualTo(9L);
        assertThat(respuesta.orElseThrow().estado()).isEqualTo(EstadoReclamacion.PENDIENTE);
    }

    @Test
    void buscar_inexistente_devuelveVacio() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuario.isActivo()).thenReturn(true);
        when(reclamacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<ReclamacionResponse> respuesta = service.buscar(99L, 1L);

        // Assert: el Controller convierte este resultado vacio en HTTP 404.
        assertThat(respuesta).isEmpty();
    }

    @Test
    void crear_publicado_quedaPendiente() {
        // Arrange
        when(hallazgoRepository.findById(9L)).thenReturn(Optional.of(hallazgo));
        when(hallazgo.getEstado()).thenReturn(EstadoHallazgo.PUBLICADO);
        when(hallazgo.getId()).thenReturn(9L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuario.isActivo()).thenReturn(true);
        when(usuario.getRol()).thenReturn(RolUsuario.COMUNIDAD);
        when(usuario.getId()).thenReturn(1L);
        when(reclamacionRepository.save(any(ReclamacionEntity.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        // Act
        ReclamacionResponse respuesta = service.crear(new CrearReclamacionRequest(9L, 1L, "Mi llavero"));

        // Assert
        assertThat(respuesta.estado()).isEqualTo(EstadoReclamacion.PENDIENTE);
        assertThat(respuesta.hallazgoId()).isEqualTo(9L);
        assertThat(respuesta.reclamanteId()).isEqualTo(1L);
        verify(reclamacionRepository).save(any(ReclamacionEntity.class));
    }

    @Test
    void crear_entregado_lanza409YNoGuarda() {
        // Arrange
        when(hallazgoRepository.findById(9L)).thenReturn(Optional.of(hallazgo));
        when(hallazgo.getEstado()).thenReturn(EstadoHallazgo.ENTREGADO);

        // Act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.crear(new CrearReclamacionRequest(9L, 1L, "Mi llavero")));

        // Assert
        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        verify(reclamacionRepository, never()).save(any());
    }

    @Test
    void retirar_pendiente_guardaEstadoRetirada() {
        // Arrange
        ReclamacionEntity reclamacion = new ReclamacionEntity(hallazgo, usuario, "Mi llavero");
        when(reclamacionRepository.findById(3L)).thenReturn(Optional.of(reclamacion));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuario.isActivo()).thenReturn(true);
        when(usuario.getRol()).thenReturn(RolUsuario.COMUNIDAD);
        when(usuario.getId()).thenReturn(1L);

        // Act
        service.retirar(3L, 1L);

        // Assert
        assertThat(reclamacion.getEstado()).isEqualTo(EstadoReclamacion.RETIRADA);
        verify(reclamacionRepository).save(reclamacion);
    }

    @Test
    void retirar_inexistente_lanza404YNoGuarda() {
        // Arrange
        when(reclamacionRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.retirar(99L, 1L));

        // Assert
        assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(reclamacionRepository, never()).save(any());
    }
}
