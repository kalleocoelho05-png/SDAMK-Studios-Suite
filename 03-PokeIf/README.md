# PokéIF

Felipe chegou ao IFCE Campus Maranguape sem o fardamento e precisa chegar à aula. Escolha um Pokémon inicial, encontre Igor Pain perto dos arbustos e conquiste a senha da catraca. A campanha passa pela entrada, pela recepção, pelo corredor e pelo laboratório.

<p align="center">
  <img src="docs/imagens/campus.png" width="48%" alt="Felipe na entrada do campus">
  <img src="docs/imagens/batalha.png" width="48%" alt="Primeiro turno da batalha contra Igor Pain">
</p>

## Como jogar

Você começa com cinco Pokébolas e pode formar uma equipe de até três Pokémon. Caminhar pelos arbustos perto de Igor pode iniciar um encontro selvagem. Enfraqueça o adversário e use **Mochila** na batalha para tentar a captura. Só é possível capturar ou fugir em encontros selvagens. O Tio da recepção repõe o estoque até cinco Pokébolas e preserva qualquer quantidade acima desse limite.

| Onde | Teclas | Ação |
| --- | --- | --- |
| Seleção inicial | A e D ou ← e → | Escolher o inicial |
| Seleção inicial | E ou Enter | Confirmar |
| Campus | W, A, S e D | Caminhar |
| Campus | E | Conversar, usar a catraca ou avançar o diálogo |
| Campus | P e depois G | Ver a equipe e alternar a lista de golpes. P fecha o menu |
| Campus | M | Abrir ou fechar a mochila. Esc também fecha |
| Escolhas de diálogo | W e S, depois E | Selecionar e confirmar uma resposta |
| Batalha | W, A, S e D ou setas | Escolher uma ação ou um golpe |
| Batalha | E ou Enter | Confirmar ou avançar a mensagem |
| Batalha | T e Esc | T abre a troca de integrante. Esc volta quando a troca é opcional |
| Evolução | E ou Enter | Iniciar a evolução e continuar |
| Tela final | Enter | Reiniciar a campanha desde a escolha do inicial |
| Qualquer tela do jogo | F11 | Alternar entre janela e tela cheia em 4:3 |

## Progressão

| Chefe | Local | Níveis dos adversários | Nível de recompensa | O que muda após a vitória |
| --- | --- | --- | --- | --- |
| Igor Pain | Entrada | 3 e 5 | 16 | Senha da catraca e treinos repetíveis |
| Godtheus | Recepção | 12 e 14 | 25 | Golpe especial para o inicial, cura e acesso ao corredor |
| Tho+ | Corredor | 22 e 24 | 36 | Liberação da passagem pelo corredor |
| Oger | Corredor | 32 e 34 | 50 | Acesso ao laboratório e ao desafio opcional |

O primeiro adversário de Igor depende do inicial escolhido. Após cada vitória principal, a equipe recupera HP e PP. Os integrantes abaixo do nível de recompensa recebem a experiência que falta para alcançá-lo. As evoluções pendentes acontecem após a batalha.

No laboratório, você decide se aceita o desafio de Wilson. Há três finais possíveis. A recompensa por vencer fica separada da equipe, mesmo quando os três espaços já estão ocupados. Feche a última fala com **E** para ver o resultado.

## Executar no Eclipse

Use um **JDK 21** e uma conexão com a internet para consultar a [PokéAPI](https://pokeapi.co/). O projeto usa Swing e AWT. O arquivo [Gson 2.13.2](src/PokeIf/lib/gson-2.13.2.jar) já acompanha o código.

1. Baixe o repositório ou clone com `git clone https://github.com/SDAMK-Studios/03-PokeIf.git`.
2. Abra o Eclipse em um workspace separado e escolha **File → Import → General → Existing Projects into Workspace**.
3. Selecione a pasta [src/PokeIf](src/PokeIf). Ela contém o projeto Java, com `src`, `res` e `lib/gson-2.13.2.jar` no classpath.
4. Execute [Principal.java](src/PokeIf/src/Principal/Principal.java) em **Run As → Java Application**.

## Executar pelo PowerShell

Na raiz do repositório, rode os comandos abaixo com o JDK no PATH.

```powershell
Set-Location src/PokeIf
$fontes = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
$cp = "bin;res;lib/gson-2.13.2.jar"
javac --release 21 -encoding UTF-8 -cp $cp -d bin @fontes
java -cp $cp Principal.Principal
```

Para verificar a progressão, os desbloqueios, a troca obrigatória, o inventário e os três resultados da campanha, execute os [testes locais](src/PokeIf/test/Principal/TesteCampanha.java) na mesma sessão após a compilação. Os testes abaixo funcionam sem internet.

```powershell
javac --release 21 -encoding UTF-8 -cp $cp -d bin test/Principal/TesteCampanha.java
java -ea -cp $cp Principal.TesteCampanha
```

## Limitações

- O progresso fica na memória durante a partida. Fechar o jogo ou reiniciar a campanha descarta a equipe e o inventário atuais.
- Dados de espécies, evoluções, imagens e golpes dependem da rede. Se a seleção inicial falhar, verifique a conexão e pressione **Enter**. Se um desafio não carregar, fale novamente com o chefe.
- O desafio final pode exigir treinamento adicional. Volte a Igor para treinar ou a Godtheus para recuperar a equipe antes de entrar no laboratório.

## Créditos

Projeto escolar de fãs da [SDAMK Studios](https://github.com/SDAMK-Studios) no IFCE Campus Maranguape. Os mapas foram produzidos com RPG Maker MZ. O jogo usa dados e imagens fornecidos pela PokéAPI e a biblioteca [Gson](https://github.com/google/gson).

PokéIF é um projeto não oficial, sem afiliação com a Nintendo, a Game Freak ou a The Pokémon Company. A [licença MIT do repositório](LICENSE) cobre o código do projeto. Marcas, personagens, ilustrações e recursos de terceiros pertencem aos respectivos titulares e têm condições próprias de uso.
