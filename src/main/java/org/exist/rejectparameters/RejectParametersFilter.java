/*
 * eXist-db REST parameter filter
 * Copyright (C) 2026 eXist Solutions GmbH
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation; either version 2.1 of the License, or (at your
 * option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE.  See the GNU Lesser General Public License for more
 * details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this library; if not, write to the Free Software Foundation, Inc.,
 * 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.exist.rejectparameters;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

/**
 * Answers 400 to every request from outside that carries one of the named
 * parameters (default {@code "_query, _xpath, _xsl, _source"}), in the query
 * string or in a web form body.
 *
 * <p>It does not close the REST server itself. For that, see "Close the REST
 * server for direct requests" in the documentation article "Security Defaults
 * since eXist-db 6.4.2".</p>
 *
 * <p>Requests which a controller forwards inside eXist-db are not checked.</p>
 */
public class RejectParametersFilter implements Filter {

    private Set<String> rejected = new HashSet<>();

    @Override
    public void init(final FilterConfig config) {
        final String names = config.getInitParameter("parameters");
        rejected = new HashSet<>(Arrays.asList(
                (names == null ? "_query, _xpath, _xsl, _source" : names).trim().split("\\s*,\\s*")));
    }

    @Override
    public void doFilter(final ServletRequest request, final ServletResponse response, final FilterChain chain)
            throws IOException, ServletException {
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding("UTF-8");   // so a form body is decoded as eXist-db would
        }
        // the container decodes the names, so %5Fxsl arrives here as _xsl
        for (final String name : request.getParameterMap().keySet()) {
            if (rejected.contains(name)) {
                ((HttpServletResponse) response).sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
