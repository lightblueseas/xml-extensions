/**
 * The MIT License
 *
 * Copyright (C) 2015 Asterios Raptis
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.astrapi69.xml;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.expectThrows;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.thoughtworks.xstream.security.ForbiddenClassException;

import io.github.astrapi69.crypt.data.hex.HexExtensions;
import io.github.astrapi69.test.object.Employee;
import io.github.astrapi69.test.object.Person;
import io.github.astrapi69.xml.crypto.file.XmlDecryptionExtensions;

/**
 * The methods that take the types refuse a type that is neither given nor one of XStream's own
 * standard types
 */
public class ANamedTypeAllowsNoOtherTypeTest
{

	private static final String EMPLOYEE = "<io.github.astrapi69.test.object.Employee><id>23</id>"
		+ "</io.github.astrapi69.test.object.Employee>";

	private static final Map<String, Class<?>> ALIASES = Map.of("employee", Employee.class);

	private static File hexFile(final String xml) throws IOException
	{
		File file = File.createTempFile("types", ".hex");
		file.deleteOnExit();
		Files.writeString(file.toPath(),
			HexExtensions.encodeHex(xml, StandardCharsets.UTF_8, true));
		return file;
	}

	private static File xmlFile(final String xml) throws IOException
	{
		File file = File.createTempFile("types", ".xml");
		file.deleteOnExit();
		Files.writeString(file.toPath(), xml);
		return file;
	}

	/** A read that is expected to end with the refusal of a type */
	interface Read
	{
		Object read() throws Exception;
	}

	private static Object[] read(final String name, final Read read)
	{
		return new Object[] { name, read };
	}

	@Test(dataProvider = "reads")
	public void aReadRefusesATypeNobodyNamed(final String name, final Read read)
	{
		ForbiddenClassException refusal = expectThrows(ForbiddenClassException.class, read::read);
		assertEquals(refusal.getMessage(), Employee.class.getName(), name);
	}

	@DataProvider
	public static Object[][] reads() throws IOException
	{
		File xml = xmlFile(EMPLOYEE);
		File hex = hexFile(EMPLOYEE);
		return new Object[][] { //
				read("loadXStreamObject(File)",
					() -> XmlExtensions.loadXStreamObject(xml, Person.class)),
				read("loadXStreamObject(File) without a type",
					() -> XmlExtensions.loadXStreamObject(xml)),
				read("loadXStreamObject(String)",
					() -> XmlExtensions.loadXStreamObject("newtest.xml", Person.class)),
				read("xstreamToJackson",
					() -> XmlFrameworkConverter.xstreamToJackson(EMPLOYEE, Person.class)),
				read("xstreamToJaxb",
					() -> XmlFrameworkConverter.xstreamToJaxb(EMPLOYEE, Person.class)),
				read("hex",
					() -> XmlDecryptionExtensions.readFromFileAsXmlAndHex(hex, ALIASES,
						Person.class)),
				read("hex in a charset", () -> XmlDecryptionExtensions.readFromFileAsXmlAndHex(hex,
					StandardCharsets.UTF_8, ALIASES, Person.class)) };
	}

}
