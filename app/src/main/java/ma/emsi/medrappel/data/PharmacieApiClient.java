/*
 * Projet       : MedRappel
 * Fichier      : PharmacieApiClient.java
 * Description  : Recherche des pharmacies autour d'une position via l'API REST Nominatim (JSON)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import ma.emsi.medrappel.model.Pharmacie;

/**
 * Consomme l'API REST publique Nominatim (OpenStreetMap) :
 * recherche des pharmacies dans une zone autour de la position courante.
 * Retourne une liste triee par distance croissante (calculee localement).
 */
public final class PharmacieApiClient {

    private PharmacieApiClient() {
    }

    public static List<Pharmacie> rechercherAutour(double latitude, double longitude)
            throws Exception {
        double delta = 0.05;
        String urlTexte = String.format(Locale.US,
                "https://nominatim.openstreetmap.org/search?q=pharmacy"
                        + "&viewbox=%.4f,%.4f,%.4f,%.4f&bounded=1&limit=20"
                        + "&addressdetails=1&format=json",
                longitude - delta, latitude + delta, longitude + delta, latitude - delta);

        HttpURLConnection connexion =
                (HttpURLConnection) new URL(urlTexte).openConnection();
        connexion.setConnectTimeout(15000);
        connexion.setReadTimeout(20000);
        connexion.setRequestMethod("GET");
        connexion.setRequestProperty("User-Agent", "MedRappel/1.0 (projet educatif Android 4IIR)");
        connexion.setRequestProperty("Accept", "application/json");

        try {
            int code = connexion.getResponseCode();
            InputStream flux = code == HttpURLConnection.HTTP_OK
                    ? connexion.getInputStream()
                    : connexion.getErrorStream();
            String body = lireTexte(flux);
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code);
            }
            return analyser(body, latitude, longitude);
        } finally {
            connexion.disconnect();
        }
    }

    private static List<Pharmacie> analyser(String body, double latitude, double longitude)
            throws Exception {
        List<Pharmacie> resultat = new ArrayList<>();
        JSONArray tableau = new JSONArray(body);
        for (int i = 0; i < tableau.length(); i++) {
            JSONObject objet = tableau.optJSONObject(i);
            if (objet == null) {
                continue;
            }
            double latPharmacie = objet.optDouble("lat", Double.NaN);
            double lonPharmacie = objet.optDouble("lon", Double.NaN);
            if (Double.isNaN(latPharmacie) || Double.isNaN(lonPharmacie)) {
                continue;
            }

            JSONObject adresseDetail = objet.optJSONObject("addressdetails");
            String nom = adresseDetail != null ? adresseDetail.optString("name", "") : "";
            String display = objet.optString("display_name", "");
            if (nom.isEmpty()) {
                String[] segments = display.split(",");
                nom = segments.length > 0 ? segments[0].trim() : "Pharmacie";
            }

            String adresse = construireAdresse(adresseDetail, display);
            String telephone = "";
            if (adresseDetail != null) {
                telephone = adresseDetail.optString("phone",
                        adresseDetail.optString("contact:phone", ""));
            }

            double distanceM = distanceMetres(latitude, longitude, latPharmacie, lonPharmacie);
            Pharmacie pharmacie = new Pharmacie(i + 1, nom, adresse,
                    formaterDistance(distanceM), false, telephone);
            pharmacie.setLatitude(latPharmacie);
            pharmacie.setLongitude(lonPharmacie);
            resultat.add(pharmacie);
        }

        final double lat0 = latitude;
        final double lon0 = longitude;
        Collections.sort(resultat, (a, b) -> Double.compare(
                distanceMetres(lat0, lon0, a.getLatitude(), a.getLongitude()),
                distanceMetres(lat0, lon0, b.getLatitude(), b.getLongitude())));
        return resultat;
    }

    private static String construireAdresse(JSONObject detail, String display) {
        if (detail != null) {
            String rue = detail.optString("road", "");
            String numero = detail.optString("house_number", "");
            String quartier = detail.optString("suburb",
                    detail.optString("city", detail.optString("town", "")));
            StringBuilder sb = new StringBuilder();
            if (!numero.isEmpty()) {
                sb.append(numero).append(' ');
            }
            if (!rue.isEmpty()) {
                sb.append(rue);
            }
            if (!quartier.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(quartier);
            }
            if (sb.length() > 0) {
                return sb.toString();
            }
        }
        String[] segments = display.split(",");
        if (segments.length >= 2) {
            return segments[0].trim() + ", " + segments[1].trim();
        }
        return display;
    }

    static double distanceMetres(double lat1, double lon1, double lat2, double lon2) {
        double rayonTerre = 6371000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return rayonTerre * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private static String formaterDistance(double metres) {
        if (metres < 1000) {
            return Math.round(metres) + " m";
        }
        return String.format(Locale.FRANCE, "%.1f km", metres / 1000.0);
    }

    private static String lireTexte(InputStream flux) throws IOException {
        if (flux == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(flux, StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                sb.append(ligne);
            }
        }
        return sb.toString();
    }
}
