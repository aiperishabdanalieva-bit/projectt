package com.example.projectt.service;

import com.example.projectt.model.Laptop;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.model.Smartphone;
import com.example.projectt.model.Television;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the products.txt format of the console version:
 * TYPE;id;name;price;releaseDate;status;brand;quantity;spec1;spec2
 */
@Service
public class FileService {

    public record ParseResult(List<Product> products, List<String> errors) {
    }

    public ParseResult loadProducts(InputStream input) {
        List<Product> result = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    result.add(parseLine(line));
                } catch (NumberFormatException e) {
                    errors.add("Line " + lineNumber + " skipped: bad number (" + e.getMessage() + ")");
                } catch (DateTimeParseException e) {
                    errors.add("Line " + lineNumber + " skipped: bad date");
                } catch (IllegalArgumentException e) {
                    errors.add("Line " + lineNumber + " skipped: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            errors.add("Error while reading file: " + e.getMessage());
        }
        return new ParseResult(result, errors);
    }

    private Product parseLine(String line) {
        String[] f = line.split(";");
        if (f.length != 10) {
            throw new IllegalArgumentException("expected 10 fields but found " + f.length);
        }
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].trim();
        }

        String type = f[0].toUpperCase();
        String id = f[1];
        String name = f[2];
        double price = Double.parseDouble(f[3]);
        LocalDate date = LocalDate.parse(f[4]);
        ProductStatus status = ProductStatus.valueOf(f[5].toUpperCase());
        String brand = f[6];
        int quantity = Integer.parseInt(f[7]);

        if (type.equals("SMARTPHONE")) {
            return new Smartphone(id, name, price, date, status, brand, quantity, Integer.parseInt(f[8]), f[9]);
        } else if (type.equals("LAPTOP")) {
            return new Laptop(id, name, price, date, status, brand, quantity, Integer.parseInt(f[8]), Boolean.parseBoolean(f[9]));
        } else if (type.equals("TELEVISION")) {
            return new Television(id, name, price, date, status, brand, quantity, Integer.parseInt(f[8]), f[9]);
        } else {
            throw new IllegalArgumentException("unknown product type " + type);
        }
    }

    /** Writes products in the same format, so the exported file can be imported again. */
    public String toText(List<Product> products) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(Product.tableHeader()).append('\n');
        for (Product p : products) {
            sb.append(toLine(p)).append('\n');
        }
        return sb.toString();
    }

    private String toLine(Product p) {
        String common = p.getId() + ";" + p.getName() + ";" + p.getPrice() + ";" + p.getReleaseDate() + ";"
                + p.getStatus() + ";" + p.getBrand() + ";" + p.getQuantity() + ";";
        if (p instanceof Smartphone s) {
            return "SMARTPHONE;" + common + s.getStorageGb() + ";" + s.getColor();
        } else if (p instanceof Laptop l) {
            return "LAPTOP;" + common + l.getRamGb() + ";" + l.hasGpu();
        } else {
            Television t = (Television) p;
            return "TELEVISION;" + common + t.getDiagonalInch() + ";" + t.getPanelType();
        }
    }
}
