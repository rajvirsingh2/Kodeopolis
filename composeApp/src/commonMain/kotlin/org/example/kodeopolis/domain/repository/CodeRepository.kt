package org.example.kodeopolis.domain.repository

import org.example.kodeopolis.domain.model.District

interface CodeRepository {
    suspend fun analyzeProject(path:String): District
}