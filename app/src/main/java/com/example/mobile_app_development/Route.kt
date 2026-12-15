package com.example.mobile_app_development

import kotlinx.serialization.Serializable

@Serializable object StudentList;
@Serializable object About;
@Serializable data class StudentDetail(val id: Int)