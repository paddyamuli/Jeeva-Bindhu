package com.pradeep.jeevabindu.model

enum class BloodGroup(val label: String, val topicKey: String) {
    A_POSITIVE("A+", "A_positive"),
    A_NEGATIVE("A-", "A_negative"),
    B_POSITIVE("B+", "B_positive"),
    B_NEGATIVE("B-", "B_negative"),
    AB_POSITIVE("AB+", "AB_positive"),
    AB_NEGATIVE("AB-", "AB_negative"),
    O_POSITIVE("O+", "O_positive"),
    O_NEGATIVE("O-", "O_negative");

    companion object {
        fun fromLabel(label: String): BloodGroup = entries.firstOrNull { it.label == label } ?: O_POSITIVE
    }
}
