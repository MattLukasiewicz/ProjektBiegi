package com.biegi.external;
import java.util.List;

import com.biegi.model.FormularzZgloszeniowy;
import com.biegi.model.Wydarzenie;

public interface BazaDanych {
    List<Wydarzenie> pobierzWydarzenia();
    void zapiszZgloszenie(FormularzZgloszeniowy formularz, int idWydarzenia);
}