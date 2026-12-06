package com.utp.tudentaria.repository;

import com.utp.tudentaria.model.Cita;
import com.utp.tudentaria.model.Doctor;
import com.utp.tudentaria.model.Rol;
import com.utp.tudentaria.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoriosTest {

    @Autowired CitaRepository citaRepository;
    @Autowired DoctorRepository doctorRepository;
    @Autowired RolRepository rolRepository;
    @Autowired UsuarioRepository usuarioRepository;

    private Cita cita(String estado) {
        Cita c = new Cita();
        c.setNombre("Ana");
        c.setApellido("Lopez");
        c.setTelephone("999888777");
        c.setEmail("ana@correo.com");
        c.setMotivo("Control");
        c.setFecha(LocalDate.now().plusDays(2));
        c.setEstado(estado);
        return c;
    }

    @Test
    void cuentaCitasPorEstadoSinDistinguirMayusculas() {
        citaRepository.save(cita("PENDIENTE"));
        citaRepository.save(cita("PENDIENTE"));
        citaRepository.save(cita("CONFIRMADA"));
        assertEquals(2, citaRepository.countByEstadoIgnoreCase("pendiente"));
        assertEquals(1, citaRepository.countByEstadoIgnoreCase("Confirmada"));
    }

    @Test
    void guardaYRecuperaDoctor() {
        Doctor d = new Doctor();
        d.setNombre("Dra. Rojas");
        d.setEspecialidad("Ortodoncia");
        Doctor guardado = doctorRepository.save(d);
        assertNotNull(guardado.getId());
        assertEquals("Ortodoncia", doctorRepository.findById(guardado.getId()).orElseThrow().getEspecialidad());
    }

    @Test
    void buscaRolPorNombre() {
        rolRepository.save(new Rol("ROLE_TEST"));
        assertTrue(rolRepository.findByNombre("ROLE_TEST").isPresent());
        assertTrue(rolRepository.findByNombre("NO_EXISTE").isEmpty());
    }

    @Test
    void buscaUsuarioPorEmailConSusRoles() {
        Rol rol = rolRepository.save(new Rol("ROLE_QA"));
        Usuario u = new Usuario();
        u.setNombre("Luis");
        u.setApellido("Diaz");
        u.setEmail("luis@tudentaria.com");
        u.setPassword("hash");
        u.setRoles(Set.of(rol));
        usuarioRepository.save(u);

        Usuario encontrado = usuarioRepository.findByEmail("luis@tudentaria.com").orElseThrow();
        assertEquals(1, encontrado.getRoles().size());
        assertTrue(usuarioRepository.findByEmail("otro@correo.com").isEmpty());
    }
}
