package com.example.gestionetudiants;

public class Etudiant {
    private int numEt;
    private String nom;
    private double noteMath;
    private double notePhys;
    private double moyenne;

    public Etudiant() {}

    public Etudiant(int numEt, String nom, double noteMath, double notePhys, double moyenne) {
        this.numEt = numEt;
        this.nom = nom;
        this.noteMath = noteMath;
        this.notePhys = notePhys;
        this.moyenne = moyenne;
    }

    // Getters et Setters
    public int getNumEt() { return numEt; }
    public void setNumEt(int numEt) { this.numEt = numEt; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getNoteMath() { return noteMath; }
    public void setNoteMath(double noteMath) { this.noteMath = noteMath; }

    public double getNotePhys() { return notePhys; }
    public void setNotePhys(double notePhys) { this.notePhys = notePhys; }

    public double getMoyenne() { return moyenne; }
    public void setMoyenne(double moyenne) { this.moyenne = moyenne; }
}
