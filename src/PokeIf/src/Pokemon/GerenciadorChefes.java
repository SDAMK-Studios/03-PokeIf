
package Pokemon;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorChefes {

    private final List<Chefe> chefes = new ArrayList<>();

    // CONSTRUTOR

    public GerenciadorChefes() {

        cadastrarChefes();
    }

    // CADASTRAR OS QUATRO CHEFES

    private void cadastrarChefes() {

        chefes.add(new Chefe(
            "Igor Pain",
            1,
            16,
            "/bosses/igorpainp/"
        ));

        chefes.add(new Chefe(
            "Godtheus",
            2,
            25,
            "/bosses/godtheus/"
        ));

        chefes.add(new Chefe(
            "Tho+",
            3,
            36,
            "/bosses/tho+/"
        ));

        chefes.add(new Chefe(
            "Oger",
            4,
            50,
            "/bosses/oger/"
        ));
    }

    // RETORNAR TODOS OS CHEFES

    public List<Chefe> getChefes() {

        return List.copyOf(chefes);
    }

    // BUSCAR CHEFE PELO NOME

    public Chefe buscarChefe(String nome) {

        for (Chefe chefe : chefes) {

            if (chefe.nome.equalsIgnoreCase(nome)) {

                return chefe;
            }
        }

        return null;
    }

    // RETORNAR PRÓXIMO CHEFE

    public Chefe getProximoChefe() {

        for (Chefe chefe : chefes) {

            if (!chefe.foiDerrotado()) {

                return chefe;
            }
        }

        return null;
    }

    // VERIFICAR SE PODE ENFRENTAR

    public boolean podeEnfrentar(Chefe chefe) {

        return chefe != null &&
               chefe == getProximoChefe();
    }

    // REGISTRAR VITÓRIA

    public void registrarVitoria(Chefe chefe) {

        if (podeEnfrentar(chefe)) {

            chefe.registrarVitoria();
        }
    }

    // QUANTIDADE DE CHEFES DERROTADOS

    public int getQuantidadeDerrotados() {

        int quantidade = 0;

        for (Chefe chefe : chefes) {

            if (chefe.foiDerrotado()) {

                quantidade++;
            }
        }

        return quantidade;
    }

    // VERIFICAR CAMPANHA CONCLUÍDA

    public boolean todosDerrotados() {

        return getQuantidadeDerrotados()
               == chefes.size();
    }
}
