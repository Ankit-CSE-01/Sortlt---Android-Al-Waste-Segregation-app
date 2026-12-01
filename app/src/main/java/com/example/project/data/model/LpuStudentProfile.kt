package com.example.project.data.model

data class LpuStudentProfile(
    val isSignedIn: Boolean = false,
    val name: String = "",
    val regId: String = "",
    val email: String = "",
    val hostelOrZone: String = DEFAULT_ZONE
) {
    companion object {
        const val DEFAULT_ZONE = "BH-4"

        val HOSTEL_AND_ZONE_OPTIONS: List<String> = listOf(
            "BH-1", "BH-2", "BH-3", "BH-4", "BH-5", "BH-6", "BH-7",
            "GH-1", "GH-2", "GH-3", "GH-4", "GH-5", "GH-6",
            "Day Scholar"
        )

        fun toLeaderboardBlockId(zone: String): String? {
            return when {
                zone.startsWith("BH-") -> "bh_${zone.removePrefix("BH-")}"
                zone.startsWith("GH-") -> "gh_${zone.removePrefix("GH-")}"
                zone == "Day Scholar" -> "block_38"
                else -> null
            }
        }
    }
}

object LpuProfileValidator {
    private val REG_ID_REGEX = Regex("^\\d{8}$")
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    data class ValidationResult(
        val nameError: String? = null,
        val regIdError: String? = null,
        val emailError: String? = null,
        val passwordError: String? = null
    ) {
        val isValid: Boolean
            get() = nameError == null && regIdError == null && emailError == null && passwordError == null
    }

    fun validate(
        name: String,
        regId: String,
        email: String,
        password: String
    ): ValidationResult {
        val trimmedName = name.trim()
        val trimmedReg = regId.trim()
        val trimmedEmail = email.trim()

        val nameError = when {
            trimmedName.isEmpty() -> "Enter your full name"
            trimmedName.length < 2 -> "Name must be at least 2 characters"
            else -> null
        }

        val regIdError = when {
            trimmedReg.isEmpty() -> "Enter your 8-digit LPU Registration No."
            !REG_ID_REGEX.matches(trimmedReg) -> "LPU Reg. No. must be 8 digits (e.g. 12214567)"
            else -> null
        }

        val emailError = when {
            trimmedEmail.isEmpty() -> "Enter your LPU or student email"
            !EMAIL_REGEX.matches(trimmedEmail) -> "Enter a valid email address"
            else -> null
        }

        val passwordError = when {
            password.isEmpty() -> "Enter a password"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }

        return ValidationResult(
            nameError = nameError,
            regIdError = regIdError,
            emailError = emailError,
            passwordError = passwordError
        )
    }
}
