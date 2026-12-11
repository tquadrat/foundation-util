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

import static java.util.Locale.ROOT;
import static org.apiguardian.api.API.Status.STABLE;
import static org.tquadrat.foundation.lang.CommonConstants.UTF8;
import static org.tquadrat.foundation.lang.Objects.requireNonNullArgument;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.zip.Checksum;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.util.internal.HashImpl;

/**
 *  <p>{@summary The definition for a wrapper around hash values of any kind.}
 *  These hashes are often used as checksums to validate the integrity of files
 *  or messages.</p>
 *
 *  @version $Id: Hash.java 1307 2026-11-27 09:50:49Z tquadrat $
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @UMLGraph.link
 *  @since 0.1.1
 */
@SuppressWarnings( "NewClassNamingConvention" )
@ClassVersion( sourceVersion = "$Id: Hash.java 1307 2026-11-27 09:50:49Z tquadrat $" )
@API( status = STABLE, since = "0.1.1" )
public sealed interface Hash extends Cloneable, Serializable
    permits HashImpl
{
        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  <p>{@summary Returns the hash as an array of bytes.}</p>
     *
     *  @return The hash value.
     */
    public byte [] bytes();

    /**
     *  <p>{@summary Creates and returns a copy of this object.}</p>
     *
     *  @return The copy of this instance.
     */
    public Hash clone();

    /**
     *  <p>{@summary Creates the hash for the given byte array, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final byte [] data, final Checksum algorithm )
    {
        return HashImpl.create( data, algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given String, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final CharSequence data, final Checksum algorithm )
    {
        return create( data, UTF8, algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given String, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  encoding    The encoding for the String.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final CharSequence data, final Charset encoding, final Checksum algorithm )
    {
        return HashImpl.create( requireNonNullArgument( data, "data" ).toString().getBytes( requireNonNullArgument( encoding, "encoding" ) ), algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given file, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     *  @throws IOException Problems to process the file.
     */
    public static Hash create( final File data, final Checksum algorithm ) throws IOException
    {
        return create( requireNonNullArgument( data, "data" ).toPath(), algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given file, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     *  @throws IOException Problems to process the file.
     */
    public static Hash create( final Path data, final Checksum algorithm ) throws IOException
    {
        return HashImpl.create( data, algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given byte array, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final byte [] data, final MessageDigest algorithm )
    {
        return HashImpl.create( data, algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given String, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final CharSequence data, final MessageDigest algorithm )
    {
        return create( data, UTF8, algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given String, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  encoding    The encoding for the String.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final CharSequence data, final Charset encoding, final MessageDigest algorithm )
    {
        return HashImpl.create( requireNonNullArgument( data, "data" ).toString().getBytes( requireNonNullArgument( encoding, "encoding" ) ), algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given file, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @throws IOException Problems to process the file.
     *  @return A new instance of {@code Hash}.
     */
    public static Hash create( final File data, final MessageDigest algorithm ) throws IOException
    {
        return create( requireNonNullArgument( data, "data" ).toPath(), algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates the hash for the given file, using the given
     *  algorithm.}</p>
     *
     *  @param  data    The input data.
     *  @param  algorithm   The algorithm
     *  @return A new instance of {@code Hash}.
     *  @throws IOException Problems to process the file.
     */
    public static Hash create( final Path data, final MessageDigest algorithm ) throws IOException
    {
        return HashImpl.create( data, algorithm );
    }   //  create()

    /**
     *  <p>{@summary Creates an instance of {@code Hash} from the given byte
     *  array.}</p>
     *
     *  @param  hashValue   The hash value.
     *  @return A new instance of {@code Hash}.
     */
    public static Hash from( final byte [] hashValue ) { return new HashImpl( hashValue ); }

    /**
     *  <p>{@summary Creates an instance of {@code Hash} from the given
     *  String.}</p>
     *
     *  @param  hashValue   The hash value.
     *  @return A new instance of {@code Hash}.
     */
    public static Hash from( final CharSequence hashValue ) { return HashImpl.from( hashValue ); }

    /**
     *  <p>{@summary Returns this hash as a number.}</p>
     *
     *  @return The number.
     */
    public default BigInteger number() { return new BigInteger( bytes() ); }

    /**
     *  <p>{@summary Validates whether the given hash value matches with this
     *  hash instance.}</p>
     *
     *  @param  hashValue   The hash value to test.
     *  @return {@true} if the hash value matches with this hash instance,
     *      {@false} otherwise.
     */
    public default boolean validate( final byte [] hashValue ) { return Arrays.equals( bytes(), hashValue ); }

    /**
     *  <p>{@summary Validates whether the given hash value matches with this
     *  hash instance.}</p>
     *
     *  @param  hashValue   The hash value to test.
     *  @return {@true} if the hash value matches with this hash instance,
     *      {@false} otherwise.
     */
    public default boolean validate( final long hashValue ) { return number().longValue() == hashValue; }

    /**
     *  <p>{@summary Validates whether the given hash value matches with this
     *  hash instance.}</p>
     *
     *  @param  hashValue   The hash value to test.
     *  @return {@true} if the hash value matches with this hash instance,
     *      {@false} otherwise.
     */
    public default boolean validate( final CharSequence hashValue )
    {
        return toString().toLowerCase( ROOT )
            .equals( requireNonNullArgument( hashValue, "hashValue" ).toString().toLowerCase( ROOT ) );
    }   //  validate()
}
//  interface Hash

/*
 *  End of File
 */