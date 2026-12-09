
package Pokemon;

public class Campanha {

    private final GerenciadorChefes gerenciadorChefes;

    private boolean catracaLiberada = false;

    private boolean recuperacaoLiberada = false;

    private boolean corredorLiberado = false;

    private boolean laboratorioLiberado = false;

    // CONSTRUTOR

    public Campanha() {

        gerenciadorChefes = new GerenciadorChefes();
    }

    // GERENCIADOR DOS CHEFES

    public GerenciadorChefes getGerenciadorChefes() {

        return gerenciadorChefes;
    }

    // REGISTRAR VITÓRIA CONTRA UM CHEFE

    public void registrarVitoria(Chefe chefe) {

        if (!gerenciadorChefes.podeEnfrentar(chefe)) {

            return;
        }

        gerenciadorChefes.registrarVitoria(chefe);

        switch (chefe.ordem) {

            case 1:

                catracaLiberada = true;

                System.out.println(
                    "Acesso à catraca desbloqueado!"
                );

                break;

            case 2:

                recuperacaoLiberada = true;

                System.out.println(
                    "Recuperação gratuita desbloqueada!"
                );

                break;

            case 3:

                corredorLiberado = true;

                System.out.println(
                    "Acesso ao corredor desbloqueado!"
                );

                break;

            case 4:

                laboratorioLiberado = true;

                System.out.println(
                    "Acesso ao laboratório desbloqueado!"
                );

                System.out.println(
                    "Campanha do PokéIF concluída!"
                );

                break;
        }
    }

    // VERIFICAR CATRACA

    public boolean isCatracaLiberada() {

        return catracaLiberada;
    }

    // VERIFICAR RECUPERAÇÃO

    public boolean isRecuperacaoLiberada() {

        return recuperacaoLiberada;
    }

    // VERIFICAR CORREDOR

    public boolean isCorredorLiberado() {

        return corredorLiberado;
    }

    // VERIFICAR LABORATÓRIO

    public boolean isLaboratorioLiberado() {

        return laboratorioLiberado;
    }

    // VERIFICAR CAMPANHA

    public boolean campanhaConcluida() {

        return gerenciadorChefes.todosDerrotados();
    }

    // RETORNAR OBJETIVO ATUAL

    public String getObjetivoAtual() {

        Chefe chefe =
            gerenciadorChefes.getProximoChefe();

        if (chefe == null) {

            return "Compareça à aula no laboratório!";
        }

        return "Encontre e derrote " + chefe.nome + "!";
    }
}
