package com.example.lab12;

public class Config {
    // ⚠️ ÉMULATEUR : Utilisez "10.0.2.2"
    // ⚠️ VRAI TÉLÉPHONE : Utilisez l'IP de votre PC (ex: "192.168.1.25")
    // Tapez 'ipconfig' dans un terminal pour la trouver.
    public static final String IP_ADRESS = "10.0.2.2"; 
    
    public static final String BASE_URL = "http://" + IP_ADRESS + "/localisation/api.php";
}
