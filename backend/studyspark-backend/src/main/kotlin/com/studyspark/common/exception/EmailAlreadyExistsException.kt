package com.studyspark.common.exception

class EmailAlreadyExistsException(email: String) :
    RuntimeException("An account with email '$email' already exists")