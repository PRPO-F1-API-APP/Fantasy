package com.F1.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import si.unilj.fri.prpo.api.model.Igralec;
import si.unilj.fri.prpo.api.model.Napoved;
import si.unilj.fri.prpo.api.model.Napoved.DvojnoMestoEnum;
import si.unilj.fri.prpo.api.model.RezultatDirke;
import si.unilj.fri.prpo.api.model.VnosLestvice;

public class FantasyServiceTest {

    static final String DIRKA = "brazil-2026";

    FantasyService service;

    @BeforeEach
    void setUp() {
        service = new FantasyService();   // vsak test dobi prazno stanje
    }

    // ---------- pomožne metode ----------

    Igralec novIgralec(String ime) {
        return service.createIgralec(new Igralec().uporabniskoIme(ime));
    }

    Napoved napoved(Long igralecId, String p1, String p2, String p3, DvojnoMestoEnum dvojno) {
        return new Napoved().igralecId(igralecId).p1(p1).p2(p2).p3(p3).dvojnoMesto(dvojno);
    }

    RezultatDirke rezultat(String p1, String p2, String p3) {
        return new RezultatDirke().p1(p1).p2(p2).p3(p3);
    }

    // Igralec odda napoved, rezultat dirke je VER, NOR, LEC; vrne točke napovedi.
    int tockeZaNapoved(String p1, String p2, String p3, DvojnoMestoEnum dvojno) {
        Igralec igralec = novIgralec("ana");
        Napoved n = service.createNapoved(DIRKA, napoved(igralec.getId(), p1, p2, p3, dvojno));
        service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));
        return n.getTocke();
    }

    // ---------- Igralci ----------

    @Test
    void testCreateIgralec() {
        Igralec a = novIgralec("ana");
        Igralec b = novIgralec("bor");

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals("ana", a.getUporabniskoIme());
    }

    @Test
    void testGetAllIgralci() {
        assertTrue(service.getAllIgralci().isEmpty());

        novIgralec("ana");
        novIgralec("bor");

        List<Igralec> vsi = service.getAllIgralci();
        assertEquals(2, vsi.size());
        assertEquals("ana", vsi.get(0).getUporabniskoIme());
        assertEquals("bor", vsi.get(1).getUporabniskoIme());
    }

    @Test
    void testGetIgralec() {
        Igralec a = novIgralec("ana");
        assertSame(a, service.getIgralec(a.getId()));
    }

    @Test
    void testGetIgralecNeObstaja() {
        assertThrows(NotFoundException.class, () -> service.getIgralec(99L));
    }

    @Test
    void testCreateIgralecNaLestvici() {
        Igralec a = novIgralec("ana");

        List<VnosLestvice> lestvica = service.getLestvica();
        assertEquals(1, lestvica.size());
        assertEquals(a.getId(), lestvica.get(0).getIgralecId());
        assertEquals(0, lestvica.get(0).getTocke());
    }

    // ---------- Napovedi ----------

    @Test
    void testCreateNapoved() {
        Igralec a = novIgralec("ana");
        Napoved vhod = napoved(a.getId(), "VER", "NOR", "LEC", null).tocke(100);

        Napoved n = service.createNapoved(DIRKA, vhod);

        assertEquals(1L, n.getId());
        assertEquals(DIRKA, n.getDirkaId());
        assertNull(n.getTocke());   // točke, ki jih pošlje klient, se zavržejo
        assertEquals(List.of(n), service.getNapovediZaDirko(DIRKA));
    }

    @Test
    void testCreateNapovedNeobstojecIgralec() {
        assertThrows(NotFoundException.class,
                () -> service.createNapoved(DIRKA, napoved(99L, "VER", "NOR", "LEC", null)));
    }

    @Test
    void testCreateNapovedPodvojenDirkac() {
        Igralec a = novIgralec("ana");
        assertThrows(BadRequestException.class,
                () -> service.createNapoved(DIRKA, napoved(a.getId(), "VER", "NOR", "VER", null)));
    }

    @Test
    void testCreateNapovedDvakratIstaDirka() {
        Igralec a = novIgralec("ana");
        service.createNapoved(DIRKA, napoved(a.getId(), "VER", "NOR", "LEC", null));

        WebApplicationException e = assertThrows(WebApplicationException.class,
                () -> service.createNapoved(DIRKA, napoved(a.getId(), "HAM", "NOR", "LEC", null)));
        assertEquals(409, e.getResponse().getStatus());
    }

    @Test
    void testCreateNapovedDrugaDirka() {
        Igralec a = novIgralec("ana");
        service.createNapoved(DIRKA, napoved(a.getId(), "VER", "NOR", "LEC", null));
        service.createNapoved("monza-2026", napoved(a.getId(), "VER", "NOR", "LEC", null));

        assertEquals(1, service.getNapovediZaDirko(DIRKA).size());
        assertEquals(1, service.getNapovediZaDirko("monza-2026").size());
    }

    @Test
    void testCreateNapovedKoncanaDirka() {
        Igralec a = novIgralec("ana");
        service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));

        WebApplicationException e = assertThrows(WebApplicationException.class,
                () -> service.createNapoved(DIRKA, napoved(a.getId(), "VER", "NOR", "LEC", null)));
        assertEquals(409, e.getResponse().getStatus());
    }

    @Test
    void testGetNapovediZaDirkoNeznana() {
        assertTrue(service.getNapovediZaDirko("neznana").isEmpty());
    }

    // ---------- Točkovanje (rezultat je VER, NOR, LEC) ----------

    @Test
    void testTockeVsePravilno() {
        assertEquals(30, tockeZaNapoved("VER", "NOR", "LEC", null));
    }

    @Test
    void testTockeVseNapacnoMesto() {
        assertEquals(15, tockeZaNapoved("NOR", "LEC", "VER", null));
    }

    @Test
    void testTockeNobenVTop3() {
        assertEquals(0, tockeZaNapoved("HAM", "RUS", "PIA", null));
    }

    @Test
    void testTockeMesano() {
        // VER pravo mesto (10), LEC v top 3 na napačnem mestu (5), HAM nič
        assertEquals(15, tockeZaNapoved("VER", "LEC", "HAM", null));
    }

    @Test
    void testTockeDvojnoPravoMesto() {
        // NOR na P2 pravilno: 10 x 2 = 20, plus 10 + 10
        assertEquals(40, tockeZaNapoved("VER", "NOR", "LEC", DvojnoMestoEnum.P2));
    }

    @Test
    void testTockeDvojnoNapacnoMesto() {
        // LEC na P2 (v top 3, napačno mesto): 5 x 2 = 10, plus VER 10, HAM 0
        assertEquals(20, tockeZaNapoved("VER", "LEC", "HAM", DvojnoMestoEnum.P2));
    }

    @Test
    void testTockeDvojnoZgresen() {
        // HAM na P3 ni v top 3: 0 x 2 = 0, plus 10 + 5
        assertEquals(15, tockeZaNapoved("VER", "LEC", "HAM", DvojnoMestoEnum.P3));
    }

    // ---------- Rezultat dirke ----------

    @Test
    void testVnesiRezultatPodvojenDirkac() {
        assertThrows(BadRequestException.class,
                () -> service.vnesiRezultat(DIRKA, rezultat("VER", "VER", "LEC")));

        // napačen vnos dirke ne sme označiti kot končane
        service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));
    }

    @Test
    void testVnesiRezultatDvakrat() {
        service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));

        WebApplicationException e = assertThrows(WebApplicationException.class,
                () -> service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC")));
        assertEquals(409, e.getResponse().getStatus());
    }

    @Test
    void testVnesiRezultatBrezNapovedi() {
        novIgralec("ana");

        List<VnosLestvice> lestvica = service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));

        assertEquals(1, lestvica.size());
        assertEquals(0, lestvica.get(0).getTocke());
    }

    @Test
    void testVnesiRezultatSestevanjeCezDirke() {
        Igralec a = novIgralec("ana");
        service.createNapoved(DIRKA, napoved(a.getId(), "VER", "NOR", "LEC", null));        // 30
        service.createNapoved("monza-2026", napoved(a.getId(), "NOR", "HAM", "RUS", null)); // 5

        service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));
        List<VnosLestvice> lestvica = service.vnesiRezultat("monza-2026", rezultat("VER", "NOR", "LEC"));

        assertEquals(35, lestvica.get(0).getTocke());
    }

    // ---------- Lestvica ----------

    @Test
    void testGetLestvicaPrazna() {
        assertTrue(service.getLestvica().isEmpty());
    }

    @Test
    void testGetLestvica() {
        Igralec ana = novIgralec("ana");
        Igralec bor = novIgralec("bor");
        Igralec cene = novIgralec("cene");
        service.createNapoved(DIRKA, napoved(ana.getId(), "HAM", "RUS", "PIA", null));  // 0
        service.createNapoved(DIRKA, napoved(bor.getId(), "VER", "NOR", "LEC", null));  // 30
        service.createNapoved(DIRKA, napoved(cene.getId(), "NOR", "LEC", "VER", null)); // 15

        List<VnosLestvice> lestvica = service.vnesiRezultat(DIRKA, rezultat("VER", "NOR", "LEC"));

        assertEquals(3, lestvica.size());

        assertEquals(1, lestvica.get(0).getMesto());
        assertEquals("bor", lestvica.get(0).getUporabniskoIme());
        assertEquals(30, lestvica.get(0).getTocke());

        assertEquals(2, lestvica.get(1).getMesto());
        assertEquals("cene", lestvica.get(1).getUporabniskoIme());
        assertEquals(15, lestvica.get(1).getTocke());

        assertEquals(3, lestvica.get(2).getMesto());
        assertEquals("ana", lestvica.get(2).getUporabniskoIme());
        assertEquals(0, lestvica.get(2).getTocke());
    }
}
