package br.org.coletivoJava.integracoes.restTypebot.implementacao;

import br.org.coletivoJava.integracoes.restTypebot.api.InfoIntegracaoRestTypebotBots;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.implementacao.AcaoApiIntegracaoAbstrato;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.api.FabTipoAgenteClienteApi;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;

@InfoIntegracaoRestTypebotBots(tipo = FabApiRestTypebotBots.ATUALIZAR_TYPEBOT)
public class IntegracaoRestTypebotAtualizarTypebot
		extends
			AcaoApiIntegracaoAbstrato {

	public IntegracaoRestTypebotAtualizarTypebot(
			final FabTipoAgenteClienteApi pTipoAgente,
			final ComoUsuario pUsuario, final java.lang.Object... pParametro) {
		super(FabApiRestTypebotBots.ATUALIZAR_TYPEBOT, pTipoAgente, pUsuario,
				pParametro);
	}
}