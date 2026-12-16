/*
 * Social World
 * Copyright (C) 2026  Mathias Sikos
 * Written with the assistance of Claude (Anthropic), 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://gnu.org>.
 */
package org.socialworld.tools.mct;


/*
 *
 * // 1. Read data that has already been calculated
File file = new File("C:/your/path/analyzer_results.txt");
ResultFileReader.AnalysisResult loadedData = ResultFileReader.readResults(file);

// 2. Define the edge profiles you are looking for (e.g. copied from the neighbouring maps)
String wantedNorth = "[0, 0, 0, -1, 0, 0, -1, -2, -1, 0]";
String wantedWest = "[0, 0, 0, 0, 0, 0, 0, 0, 0, 0]";

// North and west are constrained, east and south do not matter at all (empty/null)
List<String> matches = MapMatcher.findMatchingMaps(
    loadedData,
    wantedNorth,
    null,
    "",
    wantedWest
);

// 3. Print the results
System.out.println("Matching maps found: " + matches);

 */


import java.util.*;
import org.socialworld.tools.mct.ResultFileReader.AnalysisResult;

public class MapMatcher {

    /**
     * Sucht nach Dateinamen, die alle übergebenen Randbedingungen gleichzeitig erfüllen.
     * 
     * @param data         Das geladene AnalysisResult aus der Ergebnisdatei
     * @param targetNorth  Gesuchter Nordrand (z.B. "[0, 0, 0, 0, 0, 0, 0, 0, 0, 0]") oder null/leer
     * @param targetEast   Gesuchter Ostrand oder null/leer
     * @param targetSouth  Gesuchter Südrand oder null/leer
     * @param targetWest   Gesuchter Westrand oder null/leer
     * @return Eine Liste aller Dateinamen, die perfekt in die Lücke passen
     */
    public static List<String> findMatchingMaps(AnalysisResult data, 
                                                String targetNorth, 
                                                String targetEast, 
                                                String targetSouth, 
                                                String targetWest) {
        
        // Set zur Berechnung der Schnittmenge aller zutreffenden Dateien
        Set<String> resultSet = null;
        boolean firstConstraint = true;

        // Hilfsarray für die Schleife, um doppelten Code zu vermeiden
        String[] targets = { targetNorth, targetEast, targetSouth, targetWest };
        
        // Wir verknüpfen die gesuchten Ränder mit den entsprechenden Maps aus der Ergebnisdatei
        @SuppressWarnings("unchecked")
        Map<String, List<String>>[] borderMaps = new Map[] {
            data.northBorders,
            data.eastBorders,
            data.southBorders,
            data.westBorders
        };

        for (int i = 0; i < 4; i++) {
            String targetBorder = targets[i];
            
            // Wenn für diese Seite keine Einschränkung existiert, überspringen
            if (targetBorder == null || targetBorder.trim().isEmpty()) {
                continue;
            }

            // Hole alle Dateinamen, die diesen spezifischen Rand aufweisen
            List<String> matchingFiles = borderMaps[i].get(targetBorder.trim());
            Set<String> currentSideSet = new HashSet<>();
            
            if (matchingFiles != null) {
                currentSideSet.addAll(matchingFiles);
            }

            if (firstConstraint) {
                // Beim ersten gefundenen Kriterium initialisieren wir das Gesamtergebnis mit diesen Dateien
                resultSet = new HashSet<>(currentSideSet);
                firstConstraint = false;
            } else {
                // Bei allen folgenden Kriterien bilden wir die Schnittmenge (Durchschnitt)
                resultSet.retainAll(currentSideSet);
            }

            // Wenn die Schnittmenge zwischendurch leer wird, gibt es keine passende Map mehr
            if (resultSet.isEmpty()) {
                return Collections.emptyList();
            }
        }

        // Wenn überhaupt keine Kriterien übergeben wurden, geben wir eine leere Liste zurück
        if (resultSet == null) {
            return Collections.emptyList();
        }

        // Ergebnis sortiert zurückgeben
        List<String> finalResult = new ArrayList<>(resultSet);
        Collections.sort(finalResult);
        return finalResult;
    }
}
