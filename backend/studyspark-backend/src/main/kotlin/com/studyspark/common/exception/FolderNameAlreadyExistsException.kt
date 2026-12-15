package com.studyspark.common.exception

class FolderNameAlreadyExistsException(name: String) :
    RuntimeException("A folder named '$name' already exists")