/*
 * ============================================================================
 * Copyright © 2002-2020 by Thomas Thrien.
 * All Rights Reserved.
 * ============================================================================
 * Licensed to the public under the agreements of the GNU Lesser General Public
 * License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *      http://www.gnu.org/licenses/lgpl.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.tquadrat.foundation.util.stringconverter;

import static java.net.InetAddress.getByName;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.tquadrat.foundation.lang.CommonConstants.EMPTY_STRING;

import java.net.InetAddress;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.lang.StringConverter;
import org.tquadrat.foundation.testutil.TestBaseClass;

/**
 *  Tests for the class
 *  {@link org.tquadrat.foundation.util.stringconverter.InetAddressStringConverter}.
 *
 *  @extauthor Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: TestInetAddressConverter.java 1306 2026-11-26 22:47:55Z tquadrat $
 */
@ClassVersion( sourceVersion = "$Id: TestInetAddressConverter.java 1306 2026-11-26 22:47:55Z tquadrat $" )
@DisplayName( "org.tquadrat.foundation.util.stringconverter.TestInetAddressConverter" )
public class TestInetAddressConverter extends TestBaseClass
{
        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  The tests for
     *  {@link InetAddressStringConverter}.
     */
    @Test
    final void testInetAddressConversion()
    {
        skipThreadTest();

        final var candidate = InetAddressStringConverter.INSTANCE;
        assertNotNull( candidate );

        assertNull( candidate.fromString( null ) );
        assertNull( candidate.toString( null ) );

        assertThrows( IllegalArgumentException.class, () -> candidate.fromString( EMPTY_STRING ) );
        assertThrows( IllegalArgumentException.class, () -> candidate.fromString( " " ) );
        assertThrows( IllegalArgumentException.class, () -> candidate.fromString( "Fußpilz" ) );
        assertThrows( IllegalArgumentException.class, () -> candidate.fromString( "localhost" ) );
        assertThrows( IllegalArgumentException.class, () -> candidate.fromString( "www.ibm.com" ) );
        assertThrows( IllegalArgumentException.class, () -> candidate.fromString( "300.300.300.300" ) );
    }   //  testInetAddressConversion()

    /**
     *  The tests for
     *  {@link InetAddressStringConverter}.
     *
     *  @param  value   The value for the tests.
     */
    @ParameterizedTest
    @MethodSource( "valueProvider" )
    final void testValueConversion( final InetAddress value )
    {
        skipThreadTest();

        final var container = StringConverter.forClass( InetAddress.class );
        assertNotNull( container );
        assertTrue( container.isPresent() );
        final var candidate = container.get();
        assertNotNull( candidate );

        assertEquals( value, candidate.fromString( candidate.toString( value ) ) );
    }   //  testValueConversion()

    /**
     *  Provides test values for
     *  {@link #testValueConversion(InetAddress)}.
     *
     *  @return The test values.
     *  @throws Exception   Something unexpected went wrong.
     */
    static final Stream<InetAddress> valueProvider() throws Exception
    {
        final var retValue = Stream.of
            (
                null,
                getByName( "192.168.26.99" ),
                getByName( "fe80::11d0:aedb:6b1a:9fb7" ),
                getByName( "localhost" ),
                getByName( "1234:5678:90AB:CDEF:FEDC:BA09:8765:4321" ),
                getByName( "www.ibm.com" )
            );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  valueProvider()
}
//  class TestInetAddressConverter

/*
 *  End of File
 */