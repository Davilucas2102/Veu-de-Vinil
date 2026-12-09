package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.dto.ClienteUpdateDTO;
import br.unitins.tp1.service.ClienteService;
import jakarta.ws.rs.core.Response;

@ExtendWith(MockitoExtension.class)
class ClienteResourceTest {

    @Mock
    ClienteService service;

    @InjectMocks
    ClienteResource resource;

    private ClienteDTO dto() {
        return new ClienteDTO("Davi Lucas", "davi@example.com", "senha123", "11122233344",
                "63999990000", LocalDate.of(2000, 1, 15));
    }

    private ClienteUpdateDTO updateDto() {
        return new ClienteUpdateDTO("Davi Lucas", "davi@example.com", "11122233344",
                "63999990000", LocalDate.of(2000, 1, 15));
    }

    @Test
    void listarRetornaStatusOk() {
        when(service.findAll()).thenReturn(List.of(ResourceTestData.cliente()));
        Response response = resource.listar();
        assertEquals(200, response.getStatus());
        List<?> lista = (List<?>) response.getEntity();
        assertEquals(1, lista.size());
        assertEquals("davi@example.com", ((ClienteResponseDTO) lista.get(0)).email());
        verify(service).findAll();
    }

    @Test
    void buscarRetornaClienteEncontrado() {
        when(service.findById(1L)).thenReturn(ResourceTestData.cliente());
        Response response = resource.buscar(1L);
        assertEquals(200, response.getStatus());
        ClienteResponseDTO item = (ClienteResponseDTO) response.getEntity();
        assertEquals("Davi Lucas", item.nome());
        assertTrue(item.cadastroCompleto());
        verify(service).findById(1L);
    }

    @Test
    void inserirCriaClienteERetornaCreated() {
        when(service.create(any(ClienteDTO.class))).thenReturn(ResourceTestData.cliente());
        Response response = resource.inserir(dto());
        assertEquals(201, response.getStatus());
        ClienteResponseDTO salvo = (ClienteResponseDTO) response.getEntity();
        assertEquals("davi@example.com", salvo.email());
        verify(service).create(any(ClienteDTO.class));
    }

    @Test
    void atualizarRetornaNoContent() {
        assertEquals(204, resource.atualizar(1L, updateDto()).getStatus());
        verify(service).update(eq(1L), any(ClienteUpdateDTO.class));
    }

    @Test
    void excluirRetornaNoContent() {
        assertEquals(204, resource.excluir(1L).getStatus());
        verify(service).delete(1L);
    }
}
