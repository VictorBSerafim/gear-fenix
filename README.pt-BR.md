# Enderite Fenix

[![Switch to English](https://img.shields.io/badge/English-30363d?style=for-the-badge)](README.md)
[![Português](https://img.shields.io/badge/Portugu%C3%AAs-1f6feb?style=for-the-badge)](README.pt-BR.md)

Um plugin para Paper 1.21.4 que adiciona a Enderite, um metal do End que melhora armaduras, armas e ferramentas de netherite.

## Como conseguir

1. **Minério:** enterrado na pedra do End das ilhas externas, nunca encostado no ar. Só a picareta de netherite ou de Enderite tira algo dele. Explosões não o destroem.
2. **Fragmento:** derreta a Enderite bruta na fornalha ou no alto-forno.
3. **Barra:** junte 4 fragmentos com 4 diamantes.
4. **Molde de melhoria:** fica nos baús das cidades do End. Para copiar, coloque o molde em cima, no centro, uma pedra do End no meio, uma escama do dragão embaixo, no centro, e 6 barras de netherite nos outros espaços. Saem 2.
5. **Melhoria:** na mesa de ferraria, use o molde, uma peça de netherite e 1 barra. Encantamentos, nome, enfeite e desgaste continuam.

O minério só aparece em chunks gerados depois da instalação do plugin.

## Comparação com a netherite

| Peça | Mudança |
|---|---|
| Espada e machado | +1 de dano |
| Picareta, machado, pá e enxada | Velocidade 11 em vez de 9 |
| Armas e ferramentas | Durabilidade 2600 em vez de 2031 |
| Peitoral e calça | +1 de armadura cada |
| Todas as peças da armadura | +1 de resistência, +0,05 contra empurrão e cerca de 25% mais durabilidade |
| Armadura completa | Traz você do vazio de volta ao último lugar seguro, uma vez a cada 20 minutos |

As peças de Enderite são consertadas com barras de netherite.

Os enfeites de armadura continuam quando a peça é melhorada. Todos os desenhos aparecem na armadura vestida, e o ícone do item recebe a cor do material do enfeite.

## Armadura de netherite

O pacote de texturas também deixa a armadura de netherite comum mais detalhada, nas cores originais, no corpo e nos ícones. Os enfeites também funcionam nela. Nada mais muda, e quem recusar as texturas vê a normal.

## Escama do dragão

Quando um Dragão do End morre, cada jogador que causou dano nele recebe uma escama, direto no inventário. Nada é entregue durante a luta. Quem estiver fora do servidor, morto ou com o inventário cheio recebe assim que puder carregá-la. Dragões invocados de novo também valem.

**Peitoral alado:** na mesa de ferraria, coloque uma escama no lugar do molde, um peitoral de Enderite e um élitro. O resultado protege como o peitoral, voa como o élitro e fica com os encantamentos dos dois. Não dá para desfazer. Com um baú nas costas, pelo [Chestpack Fenix](https://github.com/VictorBSerafim/chestpack-fenix), as asas só aparecem no voo.

## Hardcore Revive

Com o [datapack Hardcore Revive](https://github.com/VictorBSerafim/hardcore-revive) instalado, as duas poções dele que duram até a morte ganham receitas de fim de jogo:

| | | |
|---|---|---|
| Barra de netherite | Estrela do Nether | Escama do dragão |
| Primeira poção | Totem da imortalidade | Segunda poção |
| Barra de Enderite | Maçã dourada encantada | Barra de Enderite |

| Para fabricar | Primeira poção | Segunda poção |
|---|---|---|
| Bedrock Essence (Resistência) | Mestre Tartaruga II | Resistência ao Fogo (8:00) |
| Axolotl Blessing (Regeneração) | Regeneração II | Cura II |

Versões mais fracas ou mais curtas das poções não servem.

## Baús gerados pelo mapa

Os Olhos do Ender e os cristais do End saem de todos os baús gerados pelo mapa, inclusive os de datapacks, então é preciso fabricá-los. A lista fica em `tirar-dos-baus`, na configuração.

## Instalação

1. Faça um backup do mundo.
2. Coloque o [`enderite-fenix-1.0.4.jar`](dist/enderite-fenix-1.0.4.jar) na pasta `plugins` do servidor.
3. Reinicie o servidor.

As texturas são oferecidas quando o jogador entra. **Para quem recusar, a armadura de Enderite vestida pode ficar invisível** e o minério parece ardósia. Para tornar as texturas obrigatórias, use `required: true` em `plugins/EnderiteFenix/config.yml`. No mesmo arquivo ficam a quantidade de minério, a chance do molde e a espera do vazio. Os textos do jogo estão em português do Brasil.

Operadores podem pegar qualquer item com `/enderite <item>`, ou um de cada com `/enderite tudo`.

## Como funciona

O jogo sem mods não mostra blocos novos, então o minério é uma ardósia infestada deitada. O jogo nunca a gera assim e ninguém consegue pegá-la no modo sobrevivência. Se você remover o plugin, as peças melhoradas continuam funcionando, mas fragmentos, barras, moldes e escamas viram chaves de desafio.

## Planos

- Arco de Enderite.
- Tridente de Enderite.

## Compilação

Você precisa do JDK 21 e da pasta de um servidor Paper 1.21.4 (build 232) que já tenha sido ligado uma vez.

```sh
./build.sh /caminho/do/jdk-21/bin /caminho/do/servidor
```

## Testes

Testado em servidores Paper 1.21.4 (build 232) locais, com um jogador simulado: receitas, melhoria das nove peças, mineração, geração do minério, baús das cidades do End, o resgate do vazio, o peitoral alado e lutas contra o dragão. As texturas ainda não foram conferidas em um cliente real.

## Licença

[MIT](LICENSE). As asas vestidas são baseadas no élitro do Minecraft, e as dos itens e do minério foram feitas com a ajuda de uma IA de imagens. Este não é um produto oficial do Minecraft e não tem ligação com a Mojang ou a Microsoft.
