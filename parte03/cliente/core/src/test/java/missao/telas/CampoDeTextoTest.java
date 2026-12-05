package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CampoDeTextoTest {

    @Test
    @DisplayName("Respeita o tamanho máximo e o filtro; ignora teclas de controle")
    void digitar() {
        CampoDeTexto nome = new CampoDeTexto("Nome", 4, CampoDeTexto::caractereDeNome, false);
        assertTrue(nome.digitar('L'));
        assertTrue(nome.digitar('í'));
        assertFalse(nome.digitar('<'));
        assertFalse(nome.digitar('\t'));
        assertFalse(nome.digitar('\r'));
        nome.digitar('v');
        nome.digitar('i');
        assertFalse(nome.digitar('a'));
        assertEquals("Lívi", nome.getTexto());
        nome.apagarUltimo();
        assertEquals("Lív", nome.getTexto());
    }

    @Test
    @DisplayName("Campo secreto mostra asteriscos, mas guarda o texto")
    void secreto() {
        CampoDeTexto senha = new CampoDeTexto("Senha", 72, CampoDeTexto::caractereDeSenha, true);
        senha.definir("abc 1!");
        assertEquals("******", senha.paraExibir());
        assertEquals("abc 1!", senha.getTexto());
        senha.limpar();
        assertEquals("", senha.paraExibir());
    }

    @Test
    @DisplayName("Endereço não aceita espaço")
    void endereco() {
        CampoDeTexto endereco = new CampoDeTexto("Servidor", 60, CampoDeTexto::caractereDeEndereco, false);
        endereco.definir("http://local host:8080");
        assertEquals("http://localhost:8080", endereco.getTexto());
    }
}
