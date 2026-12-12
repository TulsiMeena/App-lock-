package com.example.data.model

enum class AuthMethod(val displayName: String) {
  NONE("Not Configured"),
  PIN("PIN Lock"),
  PASSWORD("Password Lock"),
  PATTERN("Pattern Lock")
}
