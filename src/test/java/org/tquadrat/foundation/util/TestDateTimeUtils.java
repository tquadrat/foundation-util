/*
 * ============================================================================
 *  Copyright © 2002-2023 by Thomas Thrien.
 *  All Rights Reserved.
 * ============================================================================
 *  Licensed to the public under the agreements of the GNU Lesser General Public
 *  License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *       http://www.gnu.org/licenses/lgpl.html
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 *  WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 *  License for the specific language governing permissions and limitations
 *  under the License.
 */

package org.tquadrat.foundation.util;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.MONTHS;
import static java.time.temporal.ChronoUnit.YEARS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.tquadrat.foundation.lang.CommonConstants.EMPTY_STRING;
import static org.tquadrat.foundation.util.DateTimeUtils.replaceByCachedZoneId;
import static org.tquadrat.foundation.util.DateTimeUtils.requireInRangeArgument;
import static org.tquadrat.foundation.util.DateTimeUtils.requireNotAfterArgument;
import static org.tquadrat.foundation.util.DateTimeUtils.requireNotBeforeArgument;
import static org.tquadrat.foundation.util.DateTimeUtils.retrieveCachedZoneId;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.chrono.HijrahDate;
import java.time.chrono.JapaneseDate;
import java.time.chrono.MinguoDate;
import java.time.chrono.ThaiBuddhistDate;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAmount;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.tquadrat.foundation.exception.BlankArgumentException;
import org.tquadrat.foundation.exception.EmptyArgumentException;
import org.tquadrat.foundation.exception.NullArgumentException;
import org.tquadrat.foundation.testutil.TestBaseClass;

/**
 *  Some tests for
 *  {@link DateTimeUtils}.
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 */
@DisplayName( "org.tquadrat.foundation.util.TestDateTimeUtils" )
public class TestDateTimeUtils extends TestBaseClass
{
        /*------------------------*\
    ====** Static Initialisations **===========================================
        \*------------------------*/
    /**
     *  The reference to the cache.
     */
    private static final Map<String,ZoneId> m_Cache;

    static
    {
        try
        {
            final var field = DateTimeUtils.class.getDeclaredField( "m_ZoneIdCache" );
            field.setAccessible( true );
            //noinspection unchecked
            m_Cache = (Map<String,ZoneId>) field.get( null );
        }
        catch( final
        NoSuchFieldException | IllegalAccessException e )
        {
            throw new ExceptionInInitializerError( e );
        }
    }

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  Some tests for the time argument checks.
     *
     *  @throws Exception   Something unexpected got wrong.
     */
    @Test
    final void testArgumentChecks() throws Exception
    {
        skipThreadTest();

        assertThrows( NullArgumentException.class, () -> requireNotAfterArgument( null, "arg", Instant.now() ) );
        assertThrows( NullArgumentException.class, () -> requireNotBeforeArgument( null, "arg", Instant.now() ) );

        assertThrows( NullArgumentException.class, () -> requireNotAfterArgument( Instant.now(), null, Instant.now() ) );
        assertThrows( NullArgumentException.class, () -> requireNotBeforeArgument( Instant.now(), null, Instant.now() ) );
        assertThrows( EmptyArgumentException.class, () -> requireNotAfterArgument( Instant.now(), EMPTY_STRING, Instant.now() ) );
        assertThrows( EmptyArgumentException.class, () -> requireNotBeforeArgument( Instant.now(), EMPTY_STRING, Instant.now() ) );
        assertThrows( BlankArgumentException.class, () -> requireNotAfterArgument( Instant.now(), " ", Instant.now() ) );
        assertThrows( BlankArgumentException.class, () -> requireNotBeforeArgument( Instant.now(), " ", Instant.now() ) );

        assertThrows( NullArgumentException.class, () -> requireNotAfterArgument( Instant.now(), "name", null ) );
        assertThrows( NullArgumentException.class, () -> requireNotBeforeArgument( Instant.now(), "name", null ) );

        assertThrows( NullArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( null, "name", Instant.now(), Duration.ofHours( 1 ) ) );
        assertThrows( NullArgumentException.class, () -> requireInRangeArgument( null, "name", Instant.now(), Instant.now() ) );

        assertThrows( NullArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( Instant.now(), null, Instant.now(), Duration.ofHours( 1 ) ) );
        assertThrows( NullArgumentException.class, () -> requireInRangeArgument( Instant.now(), null, Instant.now(), Instant.now() ) );
        assertThrows( EmptyArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( Instant.now(), EMPTY_STRING, Instant.now(), Duration.ofHours( 1 ) ) );
        assertThrows( EmptyArgumentException.class, () -> requireInRangeArgument( Instant.now(), EMPTY_STRING, Instant.now(), Instant.now() ) );
        assertThrows( BlankArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( Instant.now(), " ", Instant.now(), Duration.ofHours( 1 ) ) );
        assertThrows( BlankArgumentException.class, () -> requireInRangeArgument( Instant.now(), " ", Instant.now(), Instant.now() ) );

        assertThrows( NullArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( Instant.now(), "name", null, Duration.ofHours( 1 ) ) );
        assertThrows( NullArgumentException.class, () -> requireInRangeArgument( Instant.now(), "name", null, Instant.now() ) );

        assertThrows( NullArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( Instant.now(), "name", Instant.now(), (TemporalAmount) null ) );
        assertThrows( NullArgumentException.class, () -> requireInRangeArgument( Instant.now(), "name", Instant.now(), (Temporal) null ) );

        final var arg = Instant.now();
        final var duration = Duration.ofHours( 1 );
        final var start = arg.minus( duration );
        final var end = arg.plus( duration );

        Temporal result;

        result = requireNotBeforeArgument( arg, "arg", start );
        assertNotNull( result );
        assertEquals( arg, result );
        assertThrows( IllegalArgumentException.class, () -> requireNotBeforeArgument( arg, "arg", end ) );

        result = requireNotAfterArgument( arg, "arg", end );
        assertNotNull( result );
        assertEquals( arg, result );
        assertThrows( IllegalArgumentException.class, () -> requireNotAfterArgument( arg, "arg", start ) );

        result = DateTimeUtils.requireInRangeArgument( arg, "arg", start, duration );
        assertNotNull( result );
        assertEquals( arg, result );
        assertThrows( IllegalArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( arg, "arg", end, duration ) );

        result = requireInRangeArgument( arg, "arg", start, end );
        assertNotNull( result );
        assertEquals( arg, result );
        assertThrows( IllegalArgumentException.class, () -> requireInRangeArgument( arg, "arg", end, end.plus( duration ) ) );

        final var zoneId = ZoneId.systemDefault();
        result = requireNotBeforeArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( start, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( LocalDateTime.class, result );
        assertEquals( LocalDateTime.ofInstant( arg, zoneId ), result );
        assertThrows( IllegalArgumentException.class, () -> requireNotBeforeArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( end, zoneId ) ) );

        result = requireNotAfterArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( end, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( LocalDateTime.class, result );
        assertEquals( LocalDateTime.ofInstant( arg, zoneId ), result );
        assertThrows( IllegalArgumentException.class, () -> requireNotAfterArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( start, zoneId ) ) );

        result = DateTimeUtils.requireInRangeArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( start, zoneId ), duration );
        assertNotNull( result );
        assertEquals( LocalDateTime.ofInstant( arg, zoneId ), result );
        assertThrows( IllegalArgumentException.class, () -> DateTimeUtils.requireInRangeArgument( arg, "arg", LocalDateTime.ofInstant( end, zoneId ), duration ) );

        result = requireInRangeArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( start, zoneId ), LocalDateTime.ofInstant( end, zoneId ) );
        assertNotNull( result );
        assertEquals( LocalDateTime.ofInstant( arg, zoneId ), result );
        assertThrows( IllegalArgumentException.class, () -> requireInRangeArgument( LocalDateTime.ofInstant( arg, zoneId ), "arg", LocalDateTime.ofInstant( end, zoneId ), LocalDateTime.ofInstant( end, zoneId ).plus( duration ) ) );

        result = requireNotBeforeArgument( LocalDate.ofInstant( arg, zoneId ), "arg", LocalDate.ofInstant( start, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( LocalDate.class, result );
        assertEquals( LocalDate.ofInstant( arg, zoneId ), result );

        result = requireNotBeforeArgument( LocalTime.ofInstant( arg, zoneId ), "arg", LocalTime.ofInstant( start, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( LocalTime.class, result );
        assertEquals( LocalTime.ofInstant( arg, zoneId ), result );

        result = requireNotBeforeArgument( ZonedDateTime.ofInstant( arg, zoneId ), "arg", ZonedDateTime.ofInstant( start, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( ZonedDateTime.class, result );
        assertEquals( ZonedDateTime.ofInstant( arg, zoneId ), result );

        result = requireNotBeforeArgument( OffsetDateTime.ofInstant( arg, zoneId ), "arg", OffsetDateTime.ofInstant( start, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( OffsetDateTime.class, result );
        assertEquals( OffsetDateTime.ofInstant( arg, zoneId ), result );

        result = requireNotBeforeArgument( OffsetTime.ofInstant( arg, zoneId ), "arg", OffsetTime.ofInstant( start, zoneId ) );
        assertNotNull( result );
        assertInstanceOf( OffsetTime.class, result );
        assertEquals( OffsetTime.ofInstant( arg, zoneId ), result );

        result = requireNotBeforeArgument( HijrahDate.now(), "arg", HijrahDate.now().minus( 1, DAYS ) );
        assertNotNull( result );
        assertInstanceOf( HijrahDate.class, result );

        result = requireNotBeforeArgument( JapaneseDate.now(), "arg", JapaneseDate.now().minus( 1, DAYS ) );
        assertNotNull( result );
        assertInstanceOf( JapaneseDate.class, result );

        result = requireNotBeforeArgument( MinguoDate.now(), "arg", MinguoDate.now().minus( 1, DAYS ) );
        assertNotNull( result );
        assertInstanceOf( MinguoDate.class, result );

        result = requireNotBeforeArgument( ThaiBuddhistDate.now(), "arg", ThaiBuddhistDate.now().minus( 1, DAYS ) );
        assertNotNull( result );
        assertInstanceOf( ThaiBuddhistDate.class, result );

        result = requireNotBeforeArgument( Year.now(), "arg", Year.now().minus( 1, YEARS ) );
        assertNotNull( result );
        assertInstanceOf( Year.class, result );

        result = requireNotBeforeArgument( YearMonth.now(), "arg", YearMonth.now().minus( 1, MONTHS ) );
        assertNotNull( result );
        assertInstanceOf( YearMonth.class, result );
    }   //  testArgumentChecks()

    /**
     *  Some tests for the retrieval functions.
     *
     *  @throws Exception   Something unexpected got wrong.
     */
    @Test
    final void testRetrievalMethods() throws Exception
    {
       skipThreadTest();

        ZoneId zoneId1;
        ZoneId zoneId2;

        assertTrue( m_Cache.isEmpty() );

        final var id = "Europe/Berlin";
        zoneId1 = ZoneId.of( id );
        zoneId2 = ZoneId.of( id );
        assertNotSame( zoneId1, zoneId2 );

        zoneId1 = retrieveCachedZoneId( id );
        assertNotNull( zoneId1 );
        assertFalse( m_Cache.isEmpty() );
        assertNotSame( zoneId1, zoneId2 );
        assertSame( zoneId1, retrieveCachedZoneId( id ) );
        zoneId2 = replaceByCachedZoneId( zoneId2 );
        assertSame( zoneId1, zoneId2 );
        zoneId2 = retrieveCachedZoneId( id );
        assertSame( zoneId1, zoneId2 );
    }   //  testRetrievalMethods()

    /**
     *  Validates whether the class is static.
     */
    @Test
    final void validateClass()
    {
        assertTrue( validateAsStaticClass( DateTimeUtils.class ) );
    }   //  validateClass()
}
//  class TestDateTimeUtils

/*
 *  End of File
 */