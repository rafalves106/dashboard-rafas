package br.com.falves.domain.movimentacao;

import lombok.Getter;

@Getter
public enum CategoriaMovimentacao {
    COMBUSTIVEL(TipoMovimentacao.SAIDA),
    MANUTENCAO(TipoMovimentacao.SAIDA),
    DIARIA_VIAGEM(TipoMovimentacao.SAIDA),
    TAXA_ADMINISTRATIVA(TipoMovimentacao.SAIDA),
    MULTA(TipoMovimentacao.SAIDA),
    LIMPEZA_VEICULO(TipoMovimentacao.SAIDA),

    VALOR_VIAGEM(TipoMovimentacao.ENTRADA),
    REEMBOLSO(TipoMovimentacao.ENTRADA),
    VENDA_ATIVOS(TipoMovimentacao.ENTRADA);


    private final TipoMovimentacao tipoEsperado;

    CategoriaMovimentacao(TipoMovimentacao tipo) {
        this.tipoEsperado = tipo;
    }

}