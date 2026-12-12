package cl.duoc.aseomayoristamanagementsystem.dao.impl; import cl.duoc.aseomayoristamanagementsystem.dao.ClienteDAO;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import java.util.List;

public class ClienteDAOImpl extends JdbcEntidadDAOImpl implements ClienteDAO { protected String tabla(){return "clientes";} protected String columnaId(){return "id_cliente";}

    @Override
    public List<Registro> listarMovimientos() {
        return List.of();
    }
}