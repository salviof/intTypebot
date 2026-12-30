package br.org.coletivoJava.integracoes.restTypebot.implementacao;

import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestIntTypebotResultados;
import br.org.coletivoJava.integracoes.restTypebot.api.InfoIntegracaoRestTypebotResultados;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.api.FabTipoAgenteClienteApi;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.implementacao.AcaoApiIntegracaoComOauthAbstrato;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;

@InfoIntegracaoRestTypebotResultados(tipo = FabApiRestIntTypebotResultados.LISTAR_7_DIAS)
public class IntegracaoRestTypebotListar7Dias
        extends
        AcaoApiIntegracaoComOauthAbstrato {

    public IntegracaoRestTypebotListar7Dias(
            final FabTipoAgenteClienteApi pTipoAgente,
            final ComoUsuario pUsuario, final java.lang.Object... pParametro) {
        super(FabApiRestIntTypebotResultados.LISTAR_7_DIAS, pTipoAgente, pUsuario,
                pParametro);
    }

    //    @Override
//    public String gerarCorpoRequisicao() {
//
//        String typebotId = (String) getParametros()[0];
//        int limit = (int) getParametros()[1];
//        int timeFilter = (int) getParametros()[2];
//        int cursor = (int) getParametros()[3];
//
//
//    }
    @Override
    public String gerarCorpoRequisicao() {
        return super.gerarCorpoRequisicao(); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }
}
