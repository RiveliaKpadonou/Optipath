package com.itineraire.backend_api.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jgrapht.Graph;
import org.jgrapht.alg.interfaces.SpanningTreeAlgorithm.SpanningTree;
import org.jgrapht.alg.spanning.KruskalMinimumSpanningTree;
import org.springframework.stereotype.Service;

import com.itineraire.backend_api.models.Liaison;
import com.itineraire.backend_api.models.Station;

@Service
public class AcpmService {

    private final NetworkGraphService networkGraphService;

    public AcpmService(NetworkGraphService networkGraphService) {
        this.networkGraphService = networkGraphService;
    }

    public List<Map<String, Object>> calculerACPM() {
        Graph<Station, Liaison> graph = networkGraphService.getNetworkGraph();

        KruskalMinimumSpanningTree<Station, Liaison> kruskal = new KruskalMinimumSpanningTree<>(graph);
        SpanningTree<Liaison> spanningTree = kruskal.getSpanningTree();

        List<Map<String, Object>> elementsCytoscape = new ArrayList<>();
        Set<Station> stationsInTree = new HashSet<>();
        
        // CORRECTION : On suit les IDs uniques, plus les noms !
        Set<String> idsVus = new HashSet<>(); 

        for (Liaison edge : spanningTree.getEdges()) {
            Station source = graph.getEdgeSource(edge);
            Station target = graph.getEdgeTarget(edge);

            stationsInTree.add(source);
            stationsInTree.add(target);

            // CORRECTION : On a supprimé la condition 'continue' qui effaçait les correspondances.
            // Dans un ACPM, une correspondance entre L1 et L4 fait partie de l'arbre !

            Map<String, Object> edgeData = new HashMap<>();
            edgeData.put("id", "edge-" + source.getId() + "-" + target.getId());
            // CORRECTION : On relie les arêtes avec les vrais ID uniques
            edgeData.put("source", source.getId());
            edgeData.put("target", target.getId());
            edgeData.put("weight", graph.getEdgeWeight(edge));

            Map<String, Object> edgeWrapper = new HashMap<>();
            edgeWrapper.put("data", edgeData);
            elementsCytoscape.add(edgeWrapper);
        }

        for (Station s : stationsInTree) {
            // CORRECTION : On vérifie l'ID unique
            if (!idsVus.contains(s.getId())) {
                idsVus.add(s.getId());
                
                Map<String, Object> nodeData = new HashMap<>();
                // CORRECTION : L'identifiant mathématique est l'ID
                nodeData.put("id", s.getId()); 
                // L'identifiant visuel (pour l'utilisateur) reste le Nom
                nodeData.put("label", s.getNom()); 
                
                Map<String, Object> nodeWrapper = new HashMap<>();
                nodeWrapper.put("data", nodeData);
                elementsCytoscape.add(nodeWrapper);
            }
        }

        return elementsCytoscape;
    }
}
