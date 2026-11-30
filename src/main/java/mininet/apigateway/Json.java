package mininet.apigateway;

import java.lang.reflect.RecordComponent;
import java.util.Iterator;
import java.util.Map;

/** Petit utilitaire pour écrire les réponses en JSON (objets, listes, records, textes, nombres). */
public final class Json {

    private Json() {
    }

    public static String ecrire(Object valeur) {
        StringBuilder sb = new StringBuilder();
        ecrire(valeur, sb);
        return sb.toString();
    }

    private static void ecrire(Object valeur, StringBuilder sb) {
        if (valeur == null) {
            sb.append("null");
        } else if (valeur instanceof Number || valeur instanceof Boolean) {
            sb.append(valeur);
        } else if (valeur instanceof CharSequence texte) {
            ecrireTexte(texte.toString(), sb);
        } else if (valeur instanceof Map<?, ?> map) {
            sb.append('{');
            Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> entree = it.next();
                ecrireTexte(String.valueOf(entree.getKey()), sb);
                sb.append(':');
                ecrire(entree.getValue(), sb);
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            sb.append('}');
        } else if (valeur instanceof Iterable<?> liste) {
            sb.append('[');
            Iterator<?> it = liste.iterator();
            while (it.hasNext()) {
                ecrire(it.next(), sb);
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            sb.append(']');
        } else if (valeur instanceof Record record) {
            sb.append('{');
            RecordComponent[] champs = record.getClass().getRecordComponents();
            for (int i = 0; i < champs.length; i++) {
                ecrireTexte(champs[i].getName(), sb);
                sb.append(':');
                try {
                    ecrire(champs[i].getAccessor().invoke(record), sb);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
                if (i < champs.length - 1) {
                    sb.append(',');
                }
            }
            sb.append('}');
        } else {
            ecrireTexte(valeur.toString(), sb);
        }
    }

    private static void ecrireTexte(String texte, StringBuilder sb) {
        sb.append('"');
        for (char c : texte.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
