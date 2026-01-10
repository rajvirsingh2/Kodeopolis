//package org.example.kodeopolis.di
//
//import androidx.compose.ui.graphics.Color
//import org.example.kodeopolis.algorithm.LayoutAlgorithm
//import org.example.kodeopolis.domain.model.District
//import org.example.kodeopolis.domain.model.NodeId
//import org.example.kodeopolis.domain.repository.CodeRepository
//
//actual object RepositoryProvider {
//    actual fun getCodeRepository(): CodeRepository=object: CodeRepository{
//        override suspend fun analyzeProject(path: String): District {
//            return LayoutAlgorithm.pack(NodeId("mock"),"Android Mock",emptyList(), Color.Gray)
//        }
//    }
//}