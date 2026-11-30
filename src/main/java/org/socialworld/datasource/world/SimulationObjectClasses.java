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
package org.socialworld.datasource.world;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.socialworld.objects.NoSimulationObject;
import org.socialworld.objects.SimulationObject;

/**
 * The classes a saved object may have (save concept 4.1, step 3, 2026-11-29): the public concrete subclasses of
 * SimulationObject with a public constructor without arguments, as the loader creates them. NoSimulationObject is left out,
 * it is a placeholder and never saved. The list is found on the class path under org.socialworld.objects, in folders
 * and in jar files; it only serves the proposals of the class check, never as a key.
 */
public final class SimulationObjectClasses {

	public static final String BASE_PACKAGE = "org.socialworld.objects";

	private SimulationObjectClasses() {
	}

	/**
	 * @param className a full class name
	 * @return null if a saved object may have this class, otherwise the reason in a few words
	 */
	public static String whyNotUsable(String className) {
		Class<?> type;
		try {
			type = Class.forName(className, false, SimulationObjectClasses.class.getClassLoader());
		}
		catch (ClassNotFoundException | LinkageError e) {
			return "Klasse nicht gefunden";
		}
		if (!SimulationObject.class.isAssignableFrom(type)) return "kein SimulationObject";
		if (type == NoSimulationObject.class) return "Platzhalter NoSimulationObject";
		if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) return "abstrakt";
		try {
			if (!Modifier.isPublic(type.getModifiers()) || !Modifier.isPublic(type.getDeclaredConstructor().getModifiers())) {
				return "kein öffentlicher Konstruktor ohne Argumente";
			}
		}
		catch (NoSuchMethodException e) {
			return "kein öffentlicher Konstruktor ohne Argumente";
		}
		return null;
	}

	/** @return the full names of all usable classes under org.socialworld.objects, sorted */
	public static List<String> all() {
		TreeSet<String> names = new TreeSet<String>();
		String path = BASE_PACKAGE.replace('.', '/');
		try {
			Enumeration<URL> roots = SimulationObjectClasses.class.getClassLoader().getResources(path);
			while (roots.hasMoreElements()) {
				URL root = roots.nextElement();
				if ("file".equals(root.getProtocol())) {
					collectFromFolder(new File(root.toURI()), BASE_PACKAGE, names);
				}
				else if ("jar".equals(root.getProtocol())) {
					collectFromJar(((JarURLConnection) root.openConnection()).getJarFile(), path, names);
				}
			}
		}
		catch (IOException | URISyntaxException e) {
			throw new IllegalStateException("the classes under " + BASE_PACKAGE + " could not be listed: " + e.getMessage(), e);
		}
		List<String> usable = new ArrayList<String>();
		for (String name : names) {
			if (whyNotUsable(name) == null) usable.add(name);
		}
		return usable;
	}

	private static void collectFromFolder(File folder, String packageName, TreeSet<String> names) {
		File[] files = folder.listFiles();
		if (files == null) return;
		for (File file : files) {
			if (file.isDirectory()) {
				collectFromFolder(file, packageName + "." + file.getName(), names);
			}
			else {
				addIfTopLevelClass(packageName + "." + file.getName(), names);
			}
		}
	}

	private static void collectFromJar(JarFile jar, String path, TreeSet<String> names) {
		Enumeration<JarEntry> entries = jar.entries();
		while (entries.hasMoreElements()) {
			String entry = entries.nextElement().getName();
			if (entry.startsWith(path + "/")) addIfTopLevelClass(entry.replace('/', '.'), names);
		}
	}

	/** Takes "a.b.C.class", not inner classes ("a.b.C$D.class"). */
	private static void addIfTopLevelClass(String fileName, TreeSet<String> names) {
		if (!fileName.endsWith(".class") || fileName.contains("$")) return;
		names.add(fileName.substring(0, fileName.length() - ".class".length()));
	}
}
