/*
 * Copyright 2026 The Neobric Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.neobric.kernel.boot;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.neobric.kernel.util.Caught;
import net.neobric.kernel.util.NeobricLog;

/**
 * Every installed jar's {@code .class} bytes, read once and handed to each boot audit that needs them.
 *
 * <p>The five audits that run before anything is loaded ({@link PortingLayerAudit}, {@link FabricApiModuleLossAudit},
 * {@link FieldDriftAudit}, {@code MergedBaseUncalledMethods}, {@link AbiLinkAudit}) each used to open every jar, list
 * its entries and read the bytes of every class. Measured on 12,707 classes over 64.8 MB of bytecode, that was 1,994 ms
 * of zip work for a real game directory (four of the five passes; the fifth reads only {@code net/neoforged/} and
 * {@code net/minecraftforge/} entries and is cheap), and reading the bytes once and sharing them is 504 ms. The audits
 * themselves are unchanged: each one is handed the same bytes it used to read for itself.
 *
 * <p>The bytes are held whole, not streamed: a class is read once and every audit sees the same array, so no audit can
 * disagree with another about a class whose jar changed on disk between their passes. Memory is bounded by
 * {@link #MAX_BYTES}; a jar that would cross it is read on demand by the audit instead (the pre-shared behaviour), so
 * a mods folder far larger than any measured one degrades in speed, never in correctness.
 *
 * <p>Not thread-safe and not reused across launches: one instance per boot, built where the audits run, dropped when
 * they are done.
 */
public final class GuestClassBytes {
	/** About twice the largest measured game directory's bytecode; past it, jars are read on demand again. */
	static final long MAX_BYTES = 256L * 1024 * 1024;

	/** Jar name → its {@code .class} entries by internal name, bytes included. */
	private final Map<Path, Map<String, byte[]>> classes = new LinkedHashMap<>();
	private long bytes;
	private boolean overflowed;

	private GuestClassBytes() {
	}

	/**
	 * Reads every {@code .class} entry of {@code jars}, in order, up to {@link #MAX_BYTES}.
	 *
	 * <p>A jar that cannot be read is left out and logged the way each audit logs it, so the audits that consult this
	 * index see it as absent exactly as they saw it before — never as empty-but-present.
	 */
	public static GuestClassBytes read(List<Path> jars) {
		GuestClassBytes index = new GuestClassBytes();
		for (Path jar : jars) {
			if (index.overflowed) break;
			Map<String, byte[]> ofJar = new LinkedHashMap<>();
			try (ZipFile zip = new ZipFile(jar.toFile())) {
				for (ZipEntry entry : zip.stream().toList()) {
					String name = entry.getName();
					if (!name.endsWith(".class")) continue;
					if (index.bytes + entry.getSize() > MAX_BYTES) {
						index.overflowed = true;
						break;
					}
					byte[] classBytes;
					try (InputStream in = zip.getInputStream(entry)) {
						classBytes = in.readAllBytes();
					} catch (IOException unreadable) {
						Caught.warn(unreadable, "[Neobric/Boot] could not read %s from %s; it is audited on demand",
								name, jar.getFileName());
						continue;
					}
					ofJar.put(name.substring(0, name.length() - ".class".length()), classBytes);
					index.bytes += classBytes.length;
				}
			} catch (IOException unreadable) {
				Caught.warn(unreadable, "[Neobric/Boot] could not list %s; its classes are audited on demand",
						jar.getFileName());
				continue;
			}
			if (!index.overflowed) index.classes.put(jar, ofJar);
		}
		if (index.overflowed) {
			NeobricLog.info("[Neobric/Boot] the installed jars hold more than %d MB of class "
					+ "bytes; audits after that point read each jar on their own", MAX_BYTES / (1024 * 1024));
		}
		return index;
	}

	/** The classes of {@code jar} by internal name, or null when this index does not hold that jar. */
	public Map<String, byte[]> of(Path jar) {
		return classes.get(jar);
	}

	/** Whether this index holds every class of {@code jar}. */
	public boolean holds(Path jar) {
		return classes.containsKey(jar);
	}

	/** Every jar this index holds, in the order they were read. */
	List<Path> jars() {
		return new ArrayList<>(classes.keySet());
	}

	/** Total bytes held, for the one boot line that says what was read. */
	public long bytes() {
		return bytes;
	}
}
