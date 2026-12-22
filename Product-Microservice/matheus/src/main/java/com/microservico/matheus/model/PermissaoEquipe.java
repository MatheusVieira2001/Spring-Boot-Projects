package com.microservico.matheus.model;

public enum PermissaoEquipe {
    SALAO_VISUALIZAR("SALAO", "Visualizar mesas e comandas"),
    COMANDA_ABRIR("SALAO", "Abrir comandas"),
    PEDIDO_ENVIAR_COZINHA("SALAO", "Adicionar pedidos e enviar à cozinha"),
    COMANDA_FECHAR("SALAO", "Fechar comandas e registrar o meio informado"),
    COZINHA_VISUALIZAR("COZINHA", "Visualizar a fila da cozinha"),
    COZINHA_ATUALIZAR("COZINHA", "Avançar o preparo dos pedidos");

    private final String area;
    private final String descricao;

    PermissaoEquipe(String area, String descricao) {
        this.area = area;
        this.descricao = descricao;
    }

    public String getArea() {
        return area;
    }

    public String getDescricao() {
        return descricao;
    }
}
