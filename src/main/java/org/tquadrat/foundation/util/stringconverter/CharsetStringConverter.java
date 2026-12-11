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
import static org.tquadrat.foundation.lang.Objects.isNull;
import static org.tquadrat.foundation.lang.Objects.nonNull;

import java.io.Serial;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.util.ServiceLoader;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.lang.StringConverter;

/**
 *  <p>{@summary An implementation of
 *  {@link StringConverter}
 *  for
 *  {@link Charset}
 *  values.}</p>
 *  <p>The method
 *  {@link #fromString(CharSequence)}
 *  will use
 *  {@link Charset#forName(String)}
 *  to obtain an instance of {@code Charset} based on the given value.</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: CharsetStringConverter.java 1321 2026-12-06 16:47:36Z tquadrat $
 *  @since 0.0.6
 *
 *  @UMLGraph.link
 */
@ClassVersion( sourceVersion = "$Id: CharsetStringConverter.java 1321 2026-12-06 16:47:36Z tquadrat $" )
@API( status = STABLE, since = "0.0.6" )
public final class CharsetStringConverter implements StringConverter<Charset>
{
        /*-----------*\
    ====** Constants **========================================================
        \*-----------*/
    /**
     *  <p>{@summary The error message for an invalid
     *  {@code Charset}
     *  name: {@value}.}</p>
     */
    public static final String MSG_IllegalCharsetName = "'%1$s' is not a known Charset";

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
    public static final CharsetStringConverter INSTANCE = new CharsetStringConverter();

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     */
    public CharsetStringConverter() {}

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final Charset fromString( final CharSequence source ) throws IllegalArgumentException
    {
        Charset retValue = null;
        if( nonNull( source ) )
        {
            try
            {
                retValue = Charset.forName( source.toString() );
            }
            catch( final IllegalCharsetNameException e )
            {
                throw new IllegalArgumentException( format( MSG_IllegalCharsetName, source ), e );
            }
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  fromString()

    /**
     *  <p>{@summary This method is used by the
     *  {@link ServiceLoader}
     *  to obtain the instance for this
     *  {@link StringConverter}
     *  implementation.}</p>
     *
     *  @return The instance for this {@code StringConverter} implementation.
     */
    public static final CharsetStringConverter provider() { return INSTANCE; }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString( final Charset source )
    {
        final var retValue = isNull( source ) ? null : source.name();

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  toString()
}
//  class CharsetStringConverter

/*
 *  End of File
 */