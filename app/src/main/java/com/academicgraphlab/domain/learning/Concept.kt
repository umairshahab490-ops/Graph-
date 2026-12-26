package com.academicgraphlab.domain.learning

/**
 * Universal concept model and content provenance (blueprint §10).
 * Educational content is data, never hardcoded into engines. Curriculum
 * adapters (Stage J) map authority-specific structure onto these concept IDs.
 */
enum class VerificationStatus { UNVERIFIED, REVIEWED, OFFICIAL_SOURCE }

data class ContentProvenance(
    val sourceTitle: String,
    val publisherOrAuthority: String,
    val editionYear: Int?,
    val chapterOrSection: String?,
    val verificationStatus: VerificationStatus,
    val lastReviewedIsoDate: String?,
    val licenseOrUsageRights: String,
)

data class Concept(
    val id: String,
    val subject: String,
    val title: String,
    val prerequisites: List<String>,
    val learningObjectives: List<String>,
    val provenance: ContentProvenance,
)
