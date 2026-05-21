package org.centrale.objet.woe.repository;

import org.centrale.objet.woe.model.World;

import java.io.IOException;

public interface WorldRepository {
    void save(World world) throws IOException;
    World load() throws IOException;
}
