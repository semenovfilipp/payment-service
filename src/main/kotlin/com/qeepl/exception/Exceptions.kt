package com.qeepl.exception

class BookingNotFoundException(message: String) : RuntimeException(message)

class BookingAlreadyPaidException(message: String) : RuntimeException(message)

class BookingCanceledException(message: String) : RuntimeException(message)

class PaymentAlreadyExistsException(message: String) : RuntimeException(message)

class UnauthorizedException(message: String) : RuntimeException(message)
