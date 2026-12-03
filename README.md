# 🎮 PokeIF

O **pokeIF** é um jogo retrô em perspectiva 2D que combina nostalgia com a rotina e o cotidiano dos estudantes do **IFCE Campus Maranguape**.

A narrativa acompanha um estudante (o protagonista) que chega ao campus para assistir às suas aulas, mas é barrado na entrada por estar **sem o devido fardamento escolar**. Para conquistar o direito de entrar na escola, o jogador precisa encarar uma jornada dividida em **4 fases**, duelando contra 4 personagens diferentes — culminando em um confronto contra o grande **chefão final**.

Inspirado em mecânicas clássicas e trazendo elementos visuais do *Pokémon GO* (presente inclusive na identidade visual e na logo), o **pokeIF** conta ainda com uma funcionalidade utilitária integrada: uma **agenda de contatos**.

## 🎯 Objetivos

* **Acessibilidade:** Desenvolver um jogo interativo, leve, de baixo tamanho e 100% jogável de forma offline, garantindo compatibilidade com a maioria dos dispositivos.
* **Aplicação Prática de POO:** Demonstrar a importância real dos conceitos da disciplina de Programação Orientada a Objetos na formação de desenvolvedores de software, especialmente voltada para a criação de games e sistemas de gestão.
* **Representatividade Acadêmica:** Homenagear o ecossistema do IFCE Campus Maranguape de forma lúdica e descontraída.

## 🛠 Tecnologias Utilizadas

> ⚠️ *O projeto encontra-se atualmente em fase de **planejamento e desenvolvimento teórico**.*

* **Java / JavaFX:** Linguagem principal e biblioteca gráfica para construção do ambiente 2D e das interfaces.
* **MySQL:** Banco de dados relacional planejado para persistência de dados (como informações do jogador e a agenda de contatos).
* **Git & GitHub:** Controle de versão e organização em equipe.

## 🚀 Como Executar o Projeto

De acordo com o planejamento de implantação do projeto:

1. Baixe o pacote comprimido (`.zip`) do projeto ou realize o download da versão mais recente nas *Releases*.
2. Extraia os arquivos na pasta de sua preferência no seu computador.
3. Execute o arquivo do jogo.
4. **Pronto para uso!** Não é necessária nenhuma conexão com a internet.

## 📸 Capturas de Tela e Mídias

 **Logo do Jogo:** Guardada no caminho `resources/images/logo_pokeif.png`

## 📁 Estrutura do Diretório

A organização do repositório segue uma estrutura padronizada para separar código-fonte, recursos visuais, documentação técnica e materiais de suporte:

```text
03-PokeIf
├── database/
│   ├── DER/
│   ├── DL/
│   ├── scripts/
│   └── README.md
│
├── docs/
│   ├── diagrams/
│   ├── presentations/
│   ├── ui-ux/
│       ├── mockups/
│           └── README.md
│       ├── prototypes/
│           └── README.md
│       └── wireframes/
│           └── README.md
│
│   ├── uml/
│   └── README.md
│
├── resources/
│   ├── icons/
│   ├── images/
│       ├── logo-PokeIf/
│       ├── .gitkeep
│       └── logo_SDAMK_STUDIOS.png
│   ├── sprites/
│       ├── sprites-mapa/
│           ├── corredor/
│               └── Map003.png
│           ├── entrada/
│               ├── .gitkeep
│               └── Map001.png
│           ├── laboratorio/
│               └── Map004.png
│           └── recepcao/
│               ├── .gitkeep
│               └── Map002.png
│       ├── sprites-personagens/
│           ├── igorpainp3/
│               ├── 360/
│                   ├── sprite-1-1.png
│                   ├── sprite-1-2.png
│                   ├── sprite-1-3.png
│                   └── sprite-1-4.png
│               ├── andando/
│                   ├── sprite-2-1.png
│                   ├── sprite-2-2.png
│                   ├── sprite-2-3.png
│                   └── sprite-2-4.png
│               └── parado/
│                   └── sprite-1-1.png
│           ├── matheusesp1/
│               ├── 360/
│                   ├── sprite-1-1.png
│                   ├── sprite-1-2.png
│                   ├── sprite-1-3.png
│                   └── sprite-1-4.png
│               └── andando/
│                   ├── sprite-2-1.png
│                   ├── sprite-2-2.png
│                   ├── sprite-2-3.png
│                   └── sprite-2-4.png
│           ├── protagonista-felipe/
│               ├── 360/
│                   ├── sprite-1-1.png
│                   ├── sprite-1-2.png
│                   ├── sprite-1-3.png
│                   └── sprite-1-4.png
│               └── andando/
│                   ├── sprite-2-1.png
│                   ├── sprite-2-2.png
│                   ├── sprite-2-3.png
│                   └── sprite-2-4.png
│           ├── rogerp4/
│               ├── 360/
│                   ├── sprite-1-1.png
│                   ├── sprite-1-2.png
│                   ├── sprite-1-3.png
│                   └── sprite-1-4.png
│               ├── andando/
│                   ├── sprite-2-1.png
│                   ├── sprite-2-2.png
│                   ├── sprite-2-3.png
│                   └── sprite-2-4.png
│               └── parada/
│                   └── sprite-1-1.png
│           ├── thomasp2/
│               ├── 360/
│                   ├── sprite-1-1.png
│                   ├── sprite-1-2.png
│                   ├── sprite-1-3.png
│                   └── sprite-1-4.png
│               └── andando/
│                   ├── sprite-2-1.png
│                   ├── sprite-2-2.png
│                   ├── sprite-2-3.png
│                   └── sprite-2-4.png
│           ├── sprit_Roger-removebg-preview.png
│           ├── sprit_Matheus-removebg-preview.png
│           ├── sprit_Paim-removebg-preview.png
│           ├── sprit_Thomaz-removebg-preview.png
│           └── sprit_protagonista-removebg-preview.png
│   ├── README.md
│
├── scr/
│   ├── PokeIf/
│       ├── .metadata/
│           ├── .plugins/
│           ├── .lock
│           ├── .lock_info
│           └── version.ini
│       ├── .settings/
│           ├── org.eclipse.core.resources.prefs
│           └── org.eclipse.jdt.core.prefs
│       ├── res/
│           ├── maps/
│               ├── ifce.txt
│               ├── map01.txt
│           ├── player/
│               ├── sprite andando-baixo.png
│               ├── sprite andando-cima.png
│               ├── sprite andando-direita.png
│               ├── sprite andando-esquerda.png
│               ├── sprite parado-baixo.png
│               ├── sprite parado-cima.png
│               ├── sprite parado-direita.png
│               └── sprite parado-esquerda.png
│           └── tiles/
│               ├── areia.png
│               ├── arvore.png
│               ├── grama.png
│               ├── parede.png
│               ├── pedra.png
│               └── água.png
│       ├── src/
│           ├── Entity/
│               ├── Entity.java
│               ├── Player.java
│           ├── Principal/
│               ├── KeyHandler.java
│               ├── PainelDeJogo.java
│               ├── Principal.java
│           ├── tile/
│               ├── Tile.java
│               ├── TileManager.java
│       ├── .classpath
│       ├── .gitignore
│       ├── .project
│   ├── .gitignore
│   ├── .project
│   ├── README.md
│
├── support/
│   ├── documents
│   ├── references
│   ├── tutorials
│   ├── videos
│       ├── README.md
│   ├── README.md
│
├── .gitignore
├── LICENSE
├── README.md
