package com.dlz.boot.base.util.img;

import java.io.OutputStream;

/**
 * A factory for creating MultiOutputStream objects.
 *
 * @author dk
 */
public interface IMultiOutputStream {

	/**
	 * Builds the output stream.
	 *
	 * @param params the params
	 * @return the output stream
	 */
	OutputStream buildOutputStream(Integer... params);

}
