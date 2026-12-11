/*
 * ============================================================================
 * Copyright © 2002-2026 by Thomas Thrien.
 * All Rights Reserved.
 * ============================================================================
 *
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

import static java.lang.String.format;
import static org.apiguardian.api.API.Status.STABLE;
import static org.tquadrat.foundation.lang.Objects.nonNull;
import static org.tquadrat.foundation.util.StringUtils.isEmpty;

import java.io.Serial;
import java.net.InetAddress;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.lang.StringConverter;

/**
 *  <p>{@summary The implementation of
 *  {@link StringConverter}
 *  for
 *  {@link InetAddress}
 *  values.}</p>
 *  <p>The method
 *  {@link #fromString(CharSequence)}
 *  will use
 *  {@link InetAddress#ofLiteral(String)}
 *  to create a {@code InetAddress} instance from the given value; this means,
 *  that when a host name is given as an argument &ndash; instead of an IP4 or
 *  IP6 address String &ndash; an
 *  {@link IllegalArgumentException}
 *  is thrown.</p>
 *  <p>The method
 *  {@link #toString(InetAddress)}
 *  uses
 *  {@link InetAddress#getHostAddress()}
 *  to get the IP address as a String.</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: InetAddressStringConverter.java 1306 2026-11-26 22:47:55Z tquadrat $
 *  @since 0.0.6
 *
 *  @UMLGraph.link
 */
@ClassVersion( sourceVersion = "$Id: InetAddressStringConverter.java 1306 2026-11-26 22:47:55Z tquadrat $" )
@API( status = STABLE, since = "0.0.6" )
public final class InetAddressStringConverter implements StringConverter<InetAddress>
{
        /*-----------*\
    ====** Constants **========================================================
        \*-----------*/
    /**
     *  <p>{@summary The error message about an invalid address: {@value}.}</p>
     */
    public static final String MSG_InvalidAddress = """
        "%1$s" is invalid\
        """;

        /*------------------------*\
    ====** Static Initialisations **===========================================
        \*------------------------*/
    /**
     *  <p>{@summary The serial version UID for objects of this class:
     *  {@value}.}</p>
     *
     *  @hidden
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     *  <p>{@summary An instance of this class.}</p>
     */
    public static final InetAddressStringConverter INSTANCE = new InetAddressStringConverter();

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     */
    public InetAddressStringConverter() { /* Just exists */ }

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final InetAddress fromString( final CharSequence source ) throws IllegalArgumentException
    {
        InetAddress retValue = null;
        if( nonNull( source ) )
        {
            if( isEmpty( source ) ) throw new IllegalArgumentException( format( MSG_InvalidAddress, source ) );
            retValue = InetAddress.ofLiteral( source.toString() );
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  fromString()

    /**
     *  This method is used by the
     *  {@link java.util.ServiceLoader}
     *  to obtain the instance for this
     *  {@link org.tquadrat.foundation.lang.StringConverter}
     *  implementation.
     *
     *  @return The instance for this {@code StringConverter} implementation.
     */
    public static final InetAddressStringConverter provider() { return INSTANCE; }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString( final InetAddress source )
    {
        final var retValue = nonNull( source ) ? source.getHostAddress() : null;

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  toString()
}
//  class InetAddressStringConverter

/*
 *  End of File
 */