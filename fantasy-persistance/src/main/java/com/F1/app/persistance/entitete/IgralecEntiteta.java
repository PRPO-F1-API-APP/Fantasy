package com.F1.app.persistance.entitete;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Uporabnik (igralec) fantasy igre. Ime razreda se razlikuje od generiranega
 * API modela {@code si.unilj.fri.prpo.api.model.Igralec}, da ju lahko v
 * storitvah uporabljamo skupaj brez polnih imen paketov.
 */
@Entity
@Table(name = "igralec")
@NamedQuery(name = "Igralec.findAll",
        query = "SELECT i FROM IgralecEntiteta i ORDER BY i.id")
@NamedQuery(name = "Igralec.findByUporabniskoIme",
        query = "SELECT i FROM IgralecEntiteta i WHERE i.uporabniskoIme = :uporabniskoIme")
public class IgralecEntiteta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uporabnisko_ime", nullable = false, unique = true, length = 50)
    private String uporabniskoIme;

    @Column(length = 100)
    private String ime;

    @Column(length = 100)
    private String priimek;

    // skupne točke čez vse dirke; posodobi se ob vnosu rezultata dirke
    @Column(name = "skupne_tocke", nullable = false)
    private int skupneTocke = 0;

    @Column(name = "ustvarjen", nullable = false, updatable = false)
    private Instant ustvarjen;

    @PrePersist
    void prePersist() {
        if (ustvarjen == null) {
            ustvarjen = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUporabniskoIme() {
        return uporabniskoIme;
    }

    public void setUporabniskoIme(String uporabniskoIme) {
        this.uporabniskoIme = uporabniskoIme;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPriimek() {
        return priimek;
    }

    public void setPriimek(String priimek) {
        this.priimek = priimek;
    }

    public int getSkupneTocke() {
        return skupneTocke;
    }

    public void setSkupneTocke(int skupneTocke) {
        this.skupneTocke = skupneTocke;
    }

    public Instant getUstvarjen() {
        return ustvarjen;
    }
}
