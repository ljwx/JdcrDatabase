package com.jdcr.jdcrdatabase.exception

sealed class JdcrDBException : Exception() {
    object DataEmpty : JdcrDBException()
}
