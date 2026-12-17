package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananSetrikaSaja extends LayananLaundry {
    // Implementasi layanan setrika saja
    public LayananSetrikaSaja() {
        super("Setrika Saja", 4000);
    }

    @Override
    public StatusCucian[] getTahapan() {
        return new StatusCucian[] {
            StatusCucian.DISETRIKA
        };
    }

    @Override
    public int getDurasiPerTahap() {

        return 3000;
    }
}