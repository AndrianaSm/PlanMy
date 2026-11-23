package com.example.planmy.data.network

/**
 * Response bodies captured from the local AdonisJS API (Android debug log, 2026-11-22),
 * with the email and token replaced. Error bodies follow the shapes produced by the
 * controllers and by @adonisjs/http-server / @adonisjs/auth.
 */
object Fixtures {
    const val TOKEN = "oat_TEST.dGVzdC10b2tlbg"

    private const val USER = """{"id":"6","name":"Andriana","email":"andri@example.com","createdAt":"2026-11-22T14:43:12.062+00:00","updatedAt":"2026-11-22T14:43:12.062+00:00","initials":"AN"}"""

    /** POST /api/v1/auth/login and /signup (both `serialize({ user, token })`). */
    const val AUTH_RESPONSE = """{"data":{"token":"$TOKEN","user":$USER}}"""

    /** GET /api/v1/account/profile. */
    const val PROFILE_RESPONSE = """{"data":$USER}"""

    /** POST /api/v1/events → 201. No `status`; `time`/`budget` echo the request. */
    const val EVENT_CREATED = """{"id":"3","userId":"6","name":"Birthday","eventType":"Party","date":"2026-11-05","time":"18:00","location":"Fribourg","guests":12,"budget":"100","createdAt":"2026-11-22T15:06:20.349+00:00"}"""

    /** GET /api/v1/events. */
    const val EVENT_LIST = """[{"id":"2","userId":"6","name":"Andriana","eventType":"Birthday","date":"2027-12-12","time":"12:22:00","location":"Fribourg","guests":10,"budget":"100.00","status":"PLANNING","createdAt":"2026-11-22T14:55:31.121+00:00","bookedServicesCount":0},{"id":"3","userId":"6","name":"Birthday","eventType":"Party","date":"2026-11-05","time":"18:00:00","location":"Fribourg","guests":12,"budget":"100.00","status":"CONFIRMED","createdAt":"2026-11-22T15:06:20.349+00:00","bookedServicesCount":1}]"""

    /** GET /api/v1/events/:id. */
    const val EVENT_DETAIL = """{"id":"3","userId":"6","name":"Birthday","eventType":"Party","date":"2026-11-05","time":"18:00:00","location":"Fribourg","guests":12,"budget":"100.00","status":"PLANNING","createdAt":"2026-11-22T15:06:20.349+00:00","bookings":[{"id":"1","providerId":"1","providerName":"The Garden Loft","category":"VENUE","imageUrl":"https://example.com/garden.jpg","serviceDate":"2026-11-05","price":"1800.00","paidAmount":"0.00","status":"CONFIRMED"}]}"""

    /** POST /api/v1/events/:id/bookings → 201. */
    const val BOOKING_CREATED = """{"id":"1","eventId":"3","providerId":"1","serviceDate":"2026-11-05","price":"1800","status":"CONFIRMED","createdAt":"2026-11-22T15:06:49.009+00:00"}"""

    /** GET /api/v1/providers. */
    const val PROVIDERS = """[{"id":"1","name":"The Garden Loft","category":"VENUE","description":"A bright loft with a private garden.","imageUrl":"https://example.com/garden.jpg","location":"Brooklyn, NY","rating":"4.9","reviewCount":128,"price":"1800.00","priceUnit":"PER_EVENT","maxGuests":80},{"id":"2","name":"Sage & Salt","category":"CATERING","description":null,"imageUrl":null,"location":"Brooklyn, NY","rating":null,"reviewCount":0,"price":"30.00","priceUnit":"PER_GUEST","maxGuests":null}]"""

    /** GET /api/v1/conversations. */
    const val CONVERSATIONS = """[{"id":"5","eventId":"3","eventName":"Birthday","providerId":"1","providerName":"The Garden Loft","providerImageUrl":null,"lastMessage":"See you on the 5th!","lastMessageAt":"2026-11-22T15:10:00.000Z"},{"id":"6","eventId":"3","eventName":"Birthday","providerId":"2","providerName":"Sage & Salt","providerImageUrl":null,"lastMessage":null,"lastMessageAt":null}]"""

    /** 422 from VineJS (`renderValidationErrorAsJSON`). */
    const val VALIDATION_ERROR = """{"errors":[{"message":"The password field must have at least 8 characters","rule":"minLength","field":"password","meta":{"min":8}},{"message":"The passwordConfirmation field and password field must be the same","rule":"sameAs","field":"passwordConfirmation"}]}"""

    /** 401 from the auth middleware (E_UNAUTHORIZED_ACCESS). */
    const val UNAUTHORIZED = """{"errors":[{"message":"Unauthorized access"}]}"""

    /** 400 from User.verifyCredentials (E_INVALID_CREDENTIALS). */
    const val INVALID_CREDENTIALS = """{"errors":[{"message":"Invalid user credentials"}]}"""

    /** Controller-level errors, e.g. 404 from EventsController.show. */
    const val NOT_FOUND = """{"error":"Evento non trovato"}"""
}
