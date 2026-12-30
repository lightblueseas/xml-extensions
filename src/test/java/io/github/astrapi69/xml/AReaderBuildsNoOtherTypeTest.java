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

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.ForbiddenClassException;

import io.github.astrapi69.crypt.data.hex.HexExtensions;
import io.github.astrapi69.test.object.Employee;
import io.github.astrapi69.xml.crypto.file.XmlDecryptionExtensions;
import io.github.astrapi69.xml.crypto.file.XmlEncryptionExtensions;

/**
 * The methods of 8.2 build XStream's own standard types and what their caller allowed, and no other
 * type; an {@link XStream} of the caller refuses after a call what it refused before
 */
public class AReaderBuildsNoOtherTypeTest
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
		File hexWithAlias = hexFile("<employee><id>23</id></employee>");
		return new Object[][] { //
				read("loadObject(File)", () -> XmlExtensions.loadObject(xml)),
				read("loadObject(String)", () -> XmlExtensions.loadObject("newtest.xml")),
				read("xstreamToJackson", () -> XmlFrameworkConverter.xstreamToJackson(EMPLOYEE)),
				read("xstreamToJaxb", () -> XmlFrameworkConverter.xstreamToJaxb(EMPLOYEE)),
				read("hex without a wildcard",
					() -> XmlDecryptionExtensions.readFromFileAsXmlAndHex(ALIASES, hex)),
				read("hex with another wildcard",
					() -> XmlDecryptionExtensions.readFromFileAsXmlAndHex(ALIASES, hex,
						"org.example.**")),
				read("hex by its alias",
					() -> XmlDecryptionExtensions.readFromFileAsXmlAndHex(ALIASES, hexWithAlias)),
				read("hex with an XStream",
					() -> XmlDecryptionExtensions.readFromFileAsXmlAndHex(new XStream(), ALIASES,
						hex)),
				read("hex with an XStream and a charset", () -> XmlDecryptionExtensions
					.readFromFileAsXmlAndHex(new XStream(), ALIASES, hex, "UTF-8")) };
	}

	/** One call into the library with an {@link XStream} of the caller */
	interface CallWithAnXStream
	{
		void with(XStream xstream, File file) throws Exception;
	}

	private static Object[] call(final String name, final CallWithAnXStream call)
	{
		return new Object[] { name, call };
	}

	@DataProvider
	public static Object[][] calls()
	{
		return new Object[][] { //
				call("write",
					(xstream, file) -> XmlEncryptionExtensions.writeToFileAsXmlAndHex(xstream,
						ALIASES, "a text", file)),
				call("write in a charset",
					(xstream, file) -> XmlEncryptionExtensions.writeToFileAsXmlAndHex(xstream,
						ALIASES, "a text", file, "UTF-8")),
				call("read",
					(xstream,
						file) -> assertEquals(XmlDecryptionExtensions
							.<String> readFromFileAsXmlAndHex(xstream, ALIASES, file), "a text")),
				call("read in a charset",
					(xstream,
						file) -> assertEquals(XmlDecryptionExtensions
							.<String> readFromFileAsXmlAndHex(xstream, ALIASES, file, "UTF-8"),
							"a text")) };
	}

	@Test(dataProvider = "calls")
	public void anXStreamRefusesWhatItRefusedBefore(final String name, final CallWithAnXStream call)
		throws Exception
	{
		// on another instance: an XStream keeps the refusal of a name and repeats it whatever is
		// allowed later
		expectThrows(ForbiddenClassException.class, () -> new XStream().fromXML(EMPLOYEE));
		XStream xstream = new XStream();

		call.with(xstream, hexFile("<string>a text</string>"));

		expectThrows(ForbiddenClassException.class, () -> xstream.fromXML(EMPLOYEE));
	}

}
