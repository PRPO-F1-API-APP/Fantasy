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

import si.unilj.fri.prpo.api.model.Igralec;

@ExtendWith(MockitoExtension.class)
public class IgralciResourceTest {

    @Mock FantasyService service;          // nadomesti @Inject polje
    @InjectMocks IgralciResource resource; // Mockito vstavi mock v polje

    @Test
    void testCreateIgralec() {
        Igralec vhod = new Igralec().uporabniskoIme("luka");
        Igralec shranjen = new Igralec().id(1L).uporabniskoIme("luka");
        when(service.createIgralec(vhod)).thenReturn(shranjen);

        Igralec rezultat = resource.createIgralec(vhod);

        assertSame(shranjen, rezultat);
        verify(service).createIgralec(vhod);
    }

    @Test
    void testGetAllIgralci() {
        Igralec a = new Igralec().uporabniskoIme("luka");
        Igralec b = new Igralec().uporabniskoIme("mark");
        List<Igralec> igralci = List.of(a, b);
        when(service.getAllIgralci()).thenReturn(igralci);

        List<Igralec> rezultat = resource.getAllIgralci();

        assertSame(igralci, rezultat);
        verify(service).getAllIgralci();
    }

    @Test
    void testGetIgralec() {
        Igralec igralec = new Igralec().id(1L).uporabniskoIme("luka");
        when(service.getIgralec(1L)).thenReturn(igralec);

        assertSame(igralec, resource.getIgralec(1L));
        verify(service).getIgralec(1L);
    }
}
