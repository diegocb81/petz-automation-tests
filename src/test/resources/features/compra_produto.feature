# language: pt

Funcionalidade: Compra de produto

Como um cliente da Petz
Quero poder buscar e comprar um produto
Para que eu possa receber em casa com segurança

Cenário: Realizar compra de um produto com sucesso
Dado que estou na página inicial da Petz
Quando eu busco por "Escada Baw & Miaw Grafite para Cães e Gatos"
E seleciono o primeiro produto da lista
E adiciono o produto ao carrinho
E vou para o carrinho
E clico em "Finalizar compra"
E preencho os dados de entrega e pagamento
E confirmo a compra
Então vejo a mensagem "Pedido realizado com sucesso"