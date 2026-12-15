package com.F1.app;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.NotFoundException;
import si.unilj.fri.prpo.api.model.Napoved;

@ExtendWith(MockitoExtension.class)
public class NapovediResourceTest {

    @Mock FantasyService service;          // nadomesti @Inject polje
    @InjectMocks NapovediResource resource; // Mockito vstavi mock v polje

    @Test
    void testCreateNapoved() {
        Napoved vhod = new Napoved().igralecId(1L).p1("VER").p2("NOR").p3("LEC");
        Napoved shranjena = new Napoved().id(7L).igralecId(1L).p1("VER").p2("NOR").p3("LEC");
        when(service.createNapoved("brazil-2026", vhod)).thenReturn(shranjena);

        Napoved rezultat = resource.createNapoved("brazil-2026", vhod);

        assertSame(shranjena, rezultat);
        verify(service).createNapoved("brazil-2026", vhod);
    }

    @Test
    void testCreateNapovedIzjema() {
        Napoved vhod = new Napoved().igralecId(99L).p1("VER").p2("NOR").p3("LEC");
        when(service.createNapoved("brazil-2026", vhod)).thenThrow(new NotFoundException());

        // izjema iz servisa mora priti skozi nespremenjena (Quarkus jo pretvori v 404)
        assertThrows(NotFoundException.class, () -> resource.createNapoved("brazil-2026", vhod));
    }

    @Test
    void testGetNapovediZaDirko() {
        List<Napoved> napovedi = List.of(new Napoved().id(1L), new Napoved().id(2L));
        when(service.getNapovediZaDirko("brazil-2026")).thenReturn(napovedi);

        assertSame(napovedi, resource.getNapovediZaDirko("brazil-2026"));
        verify(service).getNapovediZaDirko("brazil-2026");
    }
}
