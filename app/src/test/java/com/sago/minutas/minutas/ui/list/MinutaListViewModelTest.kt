package com.sago.minutas.minutas.ui.list

import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.minutas.domain.ListaMinutas
import com.sago.minutas.minutas.domain.ListarMinutasUseCase
import com.sago.minutas.testing.FakeMinutaRepository
import com.sago.minutas.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MinutaListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun success_pinta_items_y_pasa_el_filtro_de_vendedor() = runTest {
        val repo = FakeMinutaRepository().apply {
            listarResult = ApiResult.Success(
                ListaMinutas(
                    items = listOf(
                        FakeMinutaRepository.minuta(id = "m-1"),
                        FakeMinutaRepository.minuta(id = "m-2"),
                    ),
                    meta = FakeMinutaRepository.metaVacia(),
                )
            )
        }

        val vm = MinutaListViewModel(ListarMinutasUseCase(repo))
        vm.cargarMinutas(vendedor = "Juan Perez")

        assertEquals(2, vm.uiState.value.items.size)
        assertEquals("Juan Perez", repo.ultimoVendedor)
        assertEquals(false, vm.uiState.value.isLoading)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun network_error_conserva_estado_y_expone_la_clave() = runTest {
        val repo = FakeMinutaRepository().apply {
            listarResult = ApiResult.NetworkError
        }

        val vm = MinutaListViewModel(ListarMinutasUseCase(repo))
        vm.cargarMinutas(vendedor = "Juan Perez")

        assertEquals("error_network", vm.uiState.value.error)
        assertEquals(0, vm.uiState.value.items.size)
        assertEquals(false, vm.uiState.value.isLoading)
    }

    @Test
    fun http_error_expone_el_codigo_del_servidor() = runTest {
        val repo = FakeMinutaRepository().apply {
            listarResult = ApiResult.HttpError(403, "FORBIDDEN", "Rol insuficiente")
        }

        val vm = MinutaListViewModel(ListarMinutasUseCase(repo))
        vm.cargarMinutas()

        assertEquals("FORBIDDEN", vm.uiState.value.error)
    }
}
