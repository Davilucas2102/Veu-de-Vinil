package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.time.LocalDate;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.service.CadastroEcommerceService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CadastroEcommerceResourceTest {
    @Mock CadastroEcommerceService service;
    @InjectMocks CadastroEcommerceResource resource;
    private final CadastroResponseDTO resposta = new CadastroResponseDTO(null, List.of());

    @Test void simplesRetorna201() {
        var dto = new CadastroSimplesDTO("Cliente Teste", "novo@example.com", "senha123");
        when(service.simples(dto)).thenReturn(resposta);
        var response = resource.simples(dto);
        assertEquals(201, response.getStatus());
        assertSame(resposta, response.getEntity());
    }

    @Test void completoRetorna201() {
        var dto = new CadastroCompletoDTO("Cliente Teste", "novo@example.com", "senha123", "52998224725", "63999999999", LocalDate.of(2000,1,1), null);
        when(service.completo(dto)).thenReturn(resposta);
        assertEquals(201, resource.completo(null, dto).getStatus());
    }

    @Test void complementarRetorna200() {
        var dto = new ComplementoCadastroDTO("52998224725", "63999999999", LocalDate.of(2000,1,1), null);
        when(service.complementar(dto)).thenReturn(resposta);
        assertEquals(200, resource.complementar(null, dto).getStatus());
    }

    @Test void confereAnotacoesDeAcesso() throws Exception {
        assertTrue(CadastroEcommerceResource.class.getMethod("simples", CadastroSimplesDTO.class).isAnnotationPresent(PermitAll.class));
        assertTrue(CadastroEcommerceResource.class.getMethod("completo", br.unitins.tp1.model.UnidadeFederativa.class, CadastroCompletoDTO.class).isAnnotationPresent(PermitAll.class));
        assertArrayEquals(new String[]{"CLIENTE"}, CadastroEcommerceResource.class.getMethod("complementar", br.unitins.tp1.model.UnidadeFederativa.class, ComplementoCadastroDTO.class).getAnnotation(RolesAllowed.class).value());
    }

    @Test void ufSelecionadaCompletaEnderecoSemUfNoJson() {
        var endereco = new EnderecoDTO("77000-000", "Rua", "10", null, "Centro", "Palmas", null, true);
        var dto = new CadastroCompletoDTO("Cliente Teste", "novo@example.com", "senha123", "52998224725", "63999999999", LocalDate.of(2000,1,1), endereco);
        var selecionado = new CadastroCompletoDTO(dto.nome(), dto.email(), dto.senha(), dto.cpf(), dto.telefone(), dto.dataNascimento(), endereco.comEstado(br.unitins.tp1.model.UnidadeFederativa.TO));
        when(service.completo(selecionado)).thenReturn(resposta);
        assertEquals(201, resource.completo(br.unitins.tp1.model.UnidadeFederativa.TO, dto).getStatus());
        verify(service).completo(selecionado);
    }

    @Test void ufDivergenteRecusada() {
        var endereco = new EnderecoDTO("77000-000", "Rua", "10", null, "Centro", "Palmas", "TO", true);
        var dto = new ComplementoCadastroDTO("52998224725", "63999999999", LocalDate.of(2000,1,1), endereco);
        assertThrows(jakarta.ws.rs.BadRequestException.class, () -> resource.complementar(br.unitins.tp1.model.UnidadeFederativa.SP, dto));
        verifyNoInteractions(service);
    }
}
