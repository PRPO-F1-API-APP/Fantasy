package com.F1.app;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.unilj.fri.prpo.api.model.RezultatDirke;
import si.unilj.fri.prpo.api.model.VnosLestvice;

@ExtendWith(MockitoExtension.class)
public class DirkeResourceTest {

    @Mock FantasyService service;          // nadomesti @Inject polje
    @InjectMocks DirkeResource resource; // Mockito vstavi mock v polje

    @Test
    void testVnesiRezultat() {
        RezultatDirke rezultat = new RezultatDirke().p1("VER").p2("HAD").p3("ANT");
        List<VnosLestvice> lestvica = List.of(new VnosLestvice().mesto(1).igralecId(1L).uporabniskoIme("luka").tocke(30));
        when(service.vnesiRezultat("monza-2026", rezultat)).thenReturn(lestvica);

        assertSame(lestvica, resource.vnesiRezultat("monza-2026", rezultat));
        verify(service).vnesiRezultat("monza-2026", rezultat);
    }
}
