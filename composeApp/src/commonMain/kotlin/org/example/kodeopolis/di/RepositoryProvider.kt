@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package org.example.kodeopolis.di

import org.example.kodeopolis.domain.repository.CodeRepository

expect object RepositoryProvider {
    fun getCodeRepository(): CodeRepository
}