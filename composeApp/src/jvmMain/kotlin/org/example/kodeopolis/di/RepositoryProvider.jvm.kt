package org.example.kodeopolis.di

import org.example.kodeopolis.data.JvmCodeRepository
import org.example.kodeopolis.domain.repository.CodeRepository

actual object RepositoryProvider {
    actual fun getCodeRepository(): CodeRepository= JvmCodeRepository()
}