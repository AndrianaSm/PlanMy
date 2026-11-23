package com.example.planmy.domain.model

/** One failed rule from a VineJS validation error (422). */
data class FieldError(val field: String?, val message: String, val rule: String?)

/**
 * Every failure of a PlanMy API call. [kind] tells the UI what happened; [message] is
 * already user-readable (the backend's own text when it sent one); [cause] keeps the
 * original exception (e.g. the SerializationException) for debugging.
 */
class ApiException(
    val kind: Kind,
    val status: Int?,
    message: String,
    val fieldErrors: List<FieldError> = emptyList(),
    /** "METHOD /path" of the failing call. */
    val endpoint: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {

    enum class Kind {
        /** 400 — controller checks (`{"error": "..."}`) and E_INVALID_CREDENTIALS. */
        BadRequest,
        /** 401 — missing/expired/revoked token (`E_UNAUTHORIZED_ACCESS`). */
        Unauthorized,
        Forbidden,
        NotFound,
        /** 409 — e.g. booking an already-booked provider, deleting an event with bookings. */
        Conflict,
        /** 422 — VineJS validation; see [fieldErrors]. */
        Validation,
        /** 5xx. */
        Server,
        /** Any other non-2xx status. */
        Http,
        /** 2xx whose body doesn't match the expected contract (or isn't JSON). */
        MalformedResponse,
        /** The request never got an HTTP response (offline, server down, timeout). */
        Network,
    }

    override fun toString(): String = "ApiException($kind, status=$status, endpoint=$endpoint, message=$message)"
}
