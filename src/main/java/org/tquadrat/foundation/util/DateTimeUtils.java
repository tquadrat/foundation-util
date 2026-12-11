/*
 * ============================================================================
 *  Copyright © 2002-2026 by Thomas Thrien.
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

import static java.util.Arrays.stream;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static org.apiguardian.api.API.Status.INTERNAL;
import static org.apiguardian.api.API.Status.STABLE;
import static org.tquadrat.foundation.lang.Objects.requireNonNullArgument;
import static org.tquadrat.foundation.lang.Objects.requireNotBlankArgument;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.chrono.HijrahDate;
import java.time.chrono.JapaneseDate;
import java.time.chrono.MinguoDate;
import java.time.chrono.ThaiBuddhistDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAmount;
import java.time.zone.ZoneRulesException;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.annotation.UtilityClass;
import org.tquadrat.foundation.exception.BlankArgumentException;
import org.tquadrat.foundation.exception.EmptyArgumentException;
import org.tquadrat.foundation.exception.NullArgumentException;
import org.tquadrat.foundation.exception.PrivateConstructorForStaticClassCalledError;
import org.tquadrat.foundation.lang.SoftLazy;

/**
 *  <p>{@summary Additional helpers for the work with date/time values.}</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: DateTimeUtils.java 1334 2026-12-11 16:19:13Z tquadrat $
 *  @since 0.3.0
 *
 *  @UMLGraph.link
 */
@UtilityClass
@ClassVersion( sourceVersion = "$Id: DateTimeUtils.java 1334 2026-12-11 16:19:13Z tquadrat $" )
@API( status = STABLE, since = "0.3.0" )
public final class DateTimeUtils
{
        /*------------------------*\
    ====** Static Initialisations **===========================================
        \*------------------------*/
    /**
     *  <p>{@summary The alias map.}</p>
     *
     *  @since 0.3.0
     *  @see #createZoneIdAliasMap()
     */
    @API( status = INTERNAL, since = "0.4.0" )
    private static final SoftLazy<Map<String,String>> m_ZoneIdAliasMap;

    /**
     *  <p>{@summary The cached zone ids.}</p>
     */
    @SuppressWarnings( "StaticCollection" )
    private static final Map<String,ZoneId> m_ZoneIdCache = new HashMap<>();

    static
    {
        //---* Initialise the ZoneId Alias Map *-------------------------------
        m_ZoneIdAliasMap = SoftLazy.use( DateTimeUtils::createZoneIdAliasMap );
    }

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@noInstance}}</p>
     */
    private DateTimeUtils() { throw new PrivateConstructorForStaticClassCalledError( DateTimeUtils.class ); }

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  <p>{@summary Creates the alias map for the old (deprecated) zone ids
     *  that are used for the call to
     *  {@link ZoneId#of(String, Map)}
     *  to retrieve a
     *  {@link ZoneId}
     *  instance for the given zone id.}</p>
     *
     *  @return The alias map.
     *
     *  @since 0.4.0
     */
    @API( status = STABLE, since = "0.4.0" )
    public static final Map<String,String> createZoneIdAliasMap()
    {
        final var retValue = stream( TimeZone.getAvailableIDs() )
            .filter( id -> !ZoneId.getAvailableZoneIds().contains( id ) )
            .collect( toMap( identity(), id -> TimeZone.getTimeZone( id ).toZoneId().normalized().toString() ) );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  createZoneIdAliasMap()

    /**
     *  <p>{@summary Returns the alias map for the zone id, holding the
     *  deprecated ids.} If not yet created, the alias map will be
     *  created by a call to
     *  {@link #createZoneIdAliasMap()}
     *  and the result to that call will be cached for future calls.</p>
     *
     *  @return The alias map.
     *
     *  @see #createZoneIdAliasMap()
     *
     *  @since 0.4.0
     */
    @API( status = STABLE, since = "0.4.0" )
    public static final Map<String,String> getZoneIdAliasMap() { return m_ZoneIdAliasMap.get(); }

    /**
     *  <p>{@summary Obtains the
     *  {@link Instant}
     *  from the given
     *  {@link Temporal}.}</p>
     *
     *  @param  t   The {@code Temporal} instance.
     *  @return The related {@code Instant} instance.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    @SuppressWarnings( "OverlyComplexMethod" )
    private static final Instant obtainInstant( final Temporal t )
    {
        @SuppressWarnings( "SwitchStatementWithTooManyBranches" )
        final var retValue = switch( t )
        {
            case null -> throw new NullArgumentException( "t" );
            case final LocalTime lt -> lt.atDate( LocalDate.now() ).toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final LocalDate ld -> ld.atStartOfDay().toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final LocalDateTime ldt -> ldt.toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final OffsetTime ot -> ot.atDate( LocalDate.now() ).toInstant();

            case final Year y -> y.atDay( 1 ).atStartOfDay().toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final YearMonth ym -> ym.atDay( 1 ).atStartOfDay().toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );

            case final HijrahDate hd -> hd.atTime( LocalTime.of( 0,0 ) ).toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final JapaneseDate jd -> jd.atTime( LocalTime.of( 0,0 ) ).toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final MinguoDate md -> md.atTime( LocalTime.of( 0,0 ) ).toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            case final ThaiBuddhistDate td -> td.atTime( LocalTime.of( 0,0 ) ).toInstant( ZoneId.systemDefault().getRules().getOffset( Instant.now() ) );
            default -> Instant.from( t );
        };

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  obtainInstant()

    /**
     *  <p>{@summary Checks whether a given value is within the time range
     *  defined by the start time and the duration.}</p>
     *
     *  @param  <T> The type for {@code arg} and {@code limit}.
     *  @param  arg The value to check.
     *  @param  name    The parameter name for {@code arg}.
     *  @param  start   The start time.
     *  @param  duration    The duration.
     *  @return {@code arg} if it is within the defined range.
     *  @throws IllegalArgumentException    {@code arg} is not within the
     *      defined range.
     *  @throws NullArgumentException   {@code arg}, {@code name},
     *      {@code start}, or {@code duration} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty string.
     *  @throws BlankArgumentException  {@code name} is bĺank.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final <T extends Temporal> T requireInRangeArgument( final T arg, final String name, final T start, final TemporalAmount duration ) throws IllegalArgumentException
    {
        @SuppressWarnings( "unchecked" )
        final var retValue = (T) requireInRangeArgument( arg, name, requireNonNullArgument( start, "start" ), start.plus( requireNonNullArgument( duration, "duration" ) ) );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  requireInRangeArgument()

    /**
     *  <p>{@summary Checks whether a given value is within the time range
     *  defined by the start and the end time.}</p>
     *
     *  @param  <T> The type for {@code arg} and {@code limit}.
     *  @param  arg The value to check.
     *  @param  name    The parameter name for {@code arg}.
     *  @param  start   The start time.
     *  @param  end The end time.
     *  @return {@code arg} if it is within the defined range.
     *  @throws IllegalArgumentException    {@code arg} is not within the
     *      defined range.
     *  @throws NullArgumentException   {@code arg}, {@code name},
     *      {@code start}, or {@code duration} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty string.
     *  @throws BlankArgumentException  {@code name} is bĺank.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final <T extends Temporal> T requireInRangeArgument( final T arg, final String name, final T start, final T end ) throws IllegalArgumentException
    {
        requireNotBlankArgument( name, "name" );
        final var argInstant = obtainInstant( requireNonNullArgument( arg, "arg" ) );
        final var startInstant = obtainInstant( requireNonNullArgument( start, "start" ) );
        final var endInstant = obtainInstant( requireNonNullArgument( end, "end" ) );
        if( argInstant.isBefore( startInstant ) ) throw new IllegalArgumentException( """
            The given value %1$s is before %2$s\
            """.formatted( arg.toString(), start.toString() ) );
        if( argInstant.isAfter( endInstant ) ) throw new IllegalArgumentException( """
            The given value %1$s is after %2$s\
            """.formatted( arg.toString(), start.toString() ) );

        //---* Done *----------------------------------------------------------
        return arg;
    }   //  requireInRangeArgument()

    /**
     *  <p>{@summary Checks whether a given value is not after the given
     *  limit.}</p>
     *
     *  @param  <T> The type for {@code arg} and {@code limit}.
     *  @param  arg The value to check.
     *  @param  name    The parameter name for {@code arg}.
     *  @param  limit   The limit.
     *  @return {@code arg} if it is not after {@code limit}.
     *  @throws IllegalArgumentException    {@code arg} is after
     *      {@code limit}.
     *  @throws NullArgumentException   {@code arg}, {@code name}, or
     *      {@code limit} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty string.
     *  @throws BlankArgumentException  {@code name} is bĺank.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final <T extends Temporal> T requireNotAfterArgument( final T arg, final String name, final T limit ) throws IllegalArgumentException
    {
        requireNotBlankArgument( name, "name" );
        final var argInstant = obtainInstant( requireNonNullArgument( arg, "arg" ) );
        final var limitInstant = obtainInstant( requireNonNullArgument( limit, "limit" ) );
        if( argInstant.isAfter( limitInstant ) ) throw new IllegalArgumentException( """
            The given value %1$s is after %2$s\
            """.formatted( arg.toString(), limit.toString() ) );

        //---* Done *----------------------------------------------------------
        return arg;
    }   //  requireNotBeforeArgument()

    /**
     *  <p>{@summary Checks whether a given value is not before the given
     *  limit.}</p>
     *
     *  @param  <T> The type for {@code arg} and {@code limit}.
     *  @param  arg The value to check.
     *  @param  name    The parameter name for {@code arg}.
     *  @param  limit   The limit.
     *  @return {@code arg} if it is not before {@code limit}.
     *  @throws IllegalArgumentException    {@code arg} is before
     *      {@code limit}.
     *  @throws NullArgumentException   {@code arg}, {@code name}, or
     *      {@code limit} is {@null}.
     *  @throws EmptyArgumentException  {@code name} is the empty string.
     *  @throws BlankArgumentException  {@code name} is bĺank.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final <T extends Temporal> T requireNotBeforeArgument( final T arg, final String name, final T limit ) throws IllegalArgumentException
    {
        requireNotBlankArgument( name, "name" );
        final var argInstant = obtainInstant( requireNonNullArgument( arg, "arg" ) );
        final var limitInstant = obtainInstant( requireNonNullArgument( limit, "limit" ) );
        if( argInstant.isBefore( limitInstant ) ) throw new IllegalArgumentException( """
            The given value %1$s is before %2$s\
            """.formatted( arg.toString(), limit.toString() ) );

        //---* Done *----------------------------------------------------------
        return arg;
    }   //  requireNotBeforeArgument()

    /**
     *  <p>{@summary Replaces the given instance of
     *  {@link ZoneId}
     *  by one from the cache.}</p>
     *
     *  @param  zoneId  The instance of {@code ZoneId} that needs to be
     *      replaced.
     *  @return The instance of {@code ZoneId} from the cache; this may be the
     *      same as the argument in case the zone id was not yet in the cache.
     *
     *  @see #retrieveCachedZoneId(String)
     */
    public static final ZoneId replaceByCachedZoneId( final ZoneId zoneId )
    {
        final ZoneId retValue;
        synchronized( m_ZoneIdCache )
        {
            retValue = m_ZoneIdCache.computeIfAbsent( requireNonNullArgument( zoneId, "zoneId" ).getId(), _ -> zoneId );
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  replaceByCachedZoneId()

    /**
     *  <p>{@summary Retrieves a cached instance of
     *  {@link ZoneId}.}</p>
     *
     *  <p>Usually, each call to
     *  {@link ZoneId#of(String)}
     *  returns a new instance, even if the argument remains the same. This
     *  means that it cannot be assumed that</p>
     *  <div class="source-container"><pre>ZoneId.of( "UTC" ) == ZoneId.of( "UTC" )</pre></div>
     *  <p>returns {@true} (although it cannot be excluded either).</p>
     *  <p>If an application uses {@code ZoneId}s a lot, this could cause
     *  significant memory pressure, so it would make sense to cache them.</p>
     *  <p>This is safe because the instances of {@code ZoneId} are immutable
     *  (the documentation says, they should be treated as
     *  <i>ValueBased</i>).</p>
     *  <p>As the number of distinct timezones is limited, there is no
     *  housekeeping for the cache itself.</p>
     *
     *  @note The id strings are case-sensitive!
     *
     *  @param  id  The id for the time zone.
     *  @return The instance of {@code ZoneId} for the given id.
     *  @throws DateTimeException   The given id has an invalid format.
     *  @throws ZoneRulesException  The given id is a region id that cannot be
     *      found.
     *
     *  @see <a href="https://stackoverflow.com/a/77660700/1554195">stackoverflow: &quot;Many instances of java.time.ZoneRegion in Java heap&quot;</a>
     */
    public static final ZoneId retrieveCachedZoneId( final String id ) throws DateTimeException, ZoneRulesException
    {
        final ZoneId retValue;
        synchronized( m_ZoneIdCache )
        {
            retValue = m_ZoneIdCache.computeIfAbsent( requireNotBlankArgument( id, "id" ), ZoneId::of );
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  retrievedCachedZoneId()

    /**
     *  <p>{@summary Retrieves a cached instance of
     *  {@link ZoneId}
     *  using a map of aliases.}</p>
     *
     *  @param  id  The id for the time zone.
     *  @param  aliases A map of alias zone ids (typically abbreviations) to
     *      real zone ids.
     *  @return The instance of {@code ZoneId} for the given id.
     *  @throws DateTimeException   The given id has an invalid format.
     *  @throws ZoneRulesException  The given id is a region id that cannot be
     *      found.
     *
     *  @see #retrieveCachedZoneId(String)
     *  @see ZoneId#of(String,Map)
     */
    public static final ZoneId retrieveCachedZoneId( final String id, final Map<String,String> aliases ) throws DateTimeException, ZoneRulesException
    {
        final var zoneId = ZoneId.of( requireNonNullArgument( id, "id" ), requireNonNullArgument( aliases, "aliases" ) );
        final var retValue = replaceByCachedZoneId( zoneId );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  retrieveCacheZoneId()

    /**
     *  <p>{@summary Retrieves a cached instance of
     *  {@link ZoneId}
     *  from the given {@code temporal}.}</p>
     *
     *  @param  temporal    The temporal object.
     *  @return The instance of {@code ZoneId} for the temporal.
     *  @throws DateTimeException   The given temporal cannot be converted to a
     *      {@code ZoneId}.
     *
     *  @see #retrieveCachedZoneId(String)
     *  @see ZoneId#from(TemporalAccessor)
     */
    public static final ZoneId retrieveCachedZoneId( final TemporalAccessor temporal ) throws DateTimeException
    {
        final var zoneId = ZoneId.from( requireNonNullArgument( temporal, "temporal" ) );
        final var retValue = replaceByCachedZoneId( zoneId );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  retrieveCachedZoneId()

    /**
     *  <p>{@summary Retrieves a cached instance of
     *  {@link ZoneId}
     *  for the given offset.}</p>
     *
     *  @param  prefix  One of &quot;GMT&quot;, &quot;UTC&quot;, &quot;UT&quot;
     *      or the empty string.
     *  @param  offset  The offset.
     *  @return The instance of {@code ZoneId} for the arguments.
     *  @throws IllegalArgumentException    The prefix is not one of
     *      &quot;GMT&quot;, &quot;UTC&quot;, &quot;UT&quot; or the empty
     *      string.
     *
     *  @see #retrieveCachedZoneId(String)
     *  @see ZoneId#ofOffset(String, ZoneOffset)
     */
    public static final ZoneId retrieveCachedZoneId( final String prefix, final ZoneOffset offset ) throws IllegalArgumentException
    {
        final var zoneId = ZoneId.ofOffset( requireNonNullArgument( prefix, "prefix" ), requireNonNullArgument( offset, "offset" ) );
        final var retValue = replaceByCachedZoneId( zoneId );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  retrieveCachedZoneId()

    /**
     *  <p>{@summary Translates a
     *  {@link Period}
     *  instance to a
     *  {@link Duration}
     *  instance.}</p>
     *
     *  @param  period  The period to translate.
     *  @return The resulting duration.
     *
     *  @since 0.25.17
     */
    @API( status = STABLE, since = "0.25.17" )
    public static final Duration translatePeriodToDuration( final Period period )
    {
        final var months = requireNonNullArgument( period, "period" ).toTotalMonths();
        final var days = months * ChronoUnit.MONTHS.getDuration().getSeconds() / ChronoUnit.DAYS.getDuration().getSeconds() + (long) period.getDays();
        final var retValue = Duration.ofDays( days );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  translatePeriodToDuration()
}
//  class DateTimeUtils

/*
 *  End of File
 */