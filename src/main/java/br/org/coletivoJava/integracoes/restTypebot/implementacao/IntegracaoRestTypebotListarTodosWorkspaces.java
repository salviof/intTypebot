package br.org.coletivoJava.integracoes.restTypebot.implementacao;

import br.org.coletivoJava.integracoes.restTypebot.api.InfoIntegracaoRestTypebotWorkspace;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotWorkspace;
import br.org.coletivoJava.integracoes.restTypebot.implementacao.util.UtilIntegracaoTypebotRespostaTratamentoFino;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.RespostaWebServiceSimples;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.implementacao.AcaoApiIntegracaoAbstrato;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.api.FabTipoAgenteClienteApi;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;

@InfoIntegracaoRestTypebotWorkspace(tipo = FabApiRestTypebotWorkspace.LISTAR_TODOS_WORKSPACES)
public class IntegracaoRestTypebotListarTodosWorkspaces
        extends
        AcaoApiIntegracaoAbstrato {

    public IntegracaoRestTypebotListarTodosWorkspaces(
            final FabTipoAgenteClienteApi pTipoAgente,
            final ComoUsuario pUsuario, final java.lang.Object... pParametro) {
        super(FabApiRestTypebotWorkspace.LISTAR_TODOS_WORKSPACES, pTipoAgente,
                pUsuario, pParametro);
    }

    @Override
    protected RespostaWebServiceSimples gerarRespostaTratamentoFino(RespostaWebServiceSimples pRespostaWSSemTratamento) {
        UtilIntegracaoTypebotRespostaTratamentoFino.tratamentoFino(pRespostaWSSemTratamento);
        return pRespostaWSSemTratamento;
    }

}
