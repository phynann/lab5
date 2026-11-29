# CSRF strategy

## Credentials per chain
The single `SecurityFilterChain` (all of `/api/**`) accepts one credential type:
HTTP Basic in the `Authorization` header. It is stateless (no session, no cookies).
Form login is disabled.

## Why CSRF is disabled
CSRF abuses credentials the browser attaches automatically (cookies, cached Basic
creds on same-origin navigations are the edge case). This chain relies on a header
that script must set explicitly; a cross-site form or <img> cannot add it, and
CORS only allows http://localhost:5173 to do so. No ambient credential -> no CSRF
vector -> the token adds nothing.

## If a same-origin SPA with a session cookie were added
Use a separate chain for it and keep CSRF ON:

    http.csrf(csrf -> csrf
        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));

The SPA reads the XSRF-TOKEN cookie and echoes it in a header:

    const token = document.cookie.split('; ')
      .find(c => c.startsWith('XSRF-TOKEN='))?.split('=')[1];
    await fetch('/orders', {
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'Content-Type': 'application/json',
                 'X-XSRF-TOKEN': decodeURIComponent(token) },
      body: JSON.stringify({ productId: 2, quantity: 1 })
    });