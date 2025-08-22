# language: pt

Funcionalidade: Compra de produto

  Como um cliente da Petz
  Quero poder buscar e adicionar um produto ao carrinho
  Para que eu possa simular uma compra com segurança

  Cenário: Adicionar produto ao carrinho com sucesso
    Dado que estou na página inicial da Petz
    Quando eu busco por "Escada Baw & Miaw Grafite para Cães e Gatos"
    E seleciono o primeiro produto da lista
    E adiciono o produto ao carrinho
    E vou para o carrinho
    Então vejo o produto na sacola com o valor correspondente