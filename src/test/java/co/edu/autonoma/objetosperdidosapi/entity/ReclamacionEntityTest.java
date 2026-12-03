package co.edu.autonoma.objetosperdidosapi.entity;

import co.edu.autonoma.objetosperdidosapi.enums.EstadoReclamacion;
import co.edu.autonoma.objetosperdidosapi.enums.TipoDecision;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class ReclamacionEntityTest {
    @Test
    void registrarDecision_pendiente_cambiaEstadoAprobada() {
        // Arrange
        UsuarioEntity usuario = new UsuarioEntity();
        HallazgoEntity hallazgo = new HallazgoEntity("Llaves", "Accesorios",
                "Llaves azules", "Biblioteca", LocalDateTime.now(), usuario);
        ReclamacionEntity reclamacion = new ReclamacionEntity(hallazgo, usuario, "Mi llavero");

        // Act
        reclamacion.registrarDecision(TipoDecision.APROBADA);

        // Assert
        assertThat(reclamacion.getEstado()).isEqualTo(EstadoReclamacion.APROBADA);
    }
}
