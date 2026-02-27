import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import practicas_pca.TesterRun;

/**
 * Implementación de Bucket Sort usando hilos simples.
 * Implementa la interfaz TesterRun (definida en el JAR externo).
 *
 * Idea general:
 * - Dividir el rango de valores en `num_threads` buckets (cubetas).
 * - Repartir los números en las cubetas según su valor.
 * - Lanzar un hilo por cubeta para ordenar cada una (Collections.sort).
 * - Esperar a la finalización de todos los hilos y concatenar los resultados.
 *
 * Notas:
 * - El cálculo de `amp` usa Integer.MIN_VALUE / MAX_VALUE; esta implementación asume
 *   que los números están distribuidos en el rango entero completo, lo que puede provocar
 *   buckets vacíos o índices fuera de rango si los datos no están dentro del rango esperado.
 * - El método imprime información por cada hilo (puede eliminarse en ejecuciones de rendimiento).
 */
public class BucketSortList implements TesterRun {
    @Override
    public ArrayList<Integer> parallelSort(List<Integer> numbers, int num_threads) {
        if (num_threads == 1) {
            System.out.println("num_threads=1: ordenación secuencial");
            ArrayList<Integer> sorted = new ArrayList<>(numbers);
            Collections.sort(sorted);
            return sorted;
        }
        double max = Integer.MIN_VALUE;
        double min = Integer.MAX_VALUE;
        for(int iterator : numbers){
            if(max<=iterator){
                max = iterator;
            }
            if(min>=iterator){
                min = iterator;
            }
        }

        double amp = (max-min) / (num_threads - 1);
        ArrayList<Integer> numbersSort = new ArrayList<>();
        ArrayList<ArrayList<Integer>> listaBuckets = new ArrayList<>(num_threads);
        for(int i = 0; i < num_threads; i++) {
            listaBuckets.add(new ArrayList<>());
        }
        double minAbsoluto = Math.abs(min);
        for(int number : numbers) {
            int indice = (int) Math.round(((double) number + minAbsoluto) / amp);
            if(indice < 0){
                indice = 0;
            }
            if(indice >= num_threads){
                indice = num_threads-1;
            }
            ArrayList<Integer> bucketIndividual = listaBuckets.get(indice);
            bucketIndividual.add(number);
        }

        Thread[] threads = new Thread[num_threads];
        int i = 0;
        for (ArrayList<Integer> listaBucket : listaBuckets) {
            int numberBucket = i;
            ArrayList<Integer> correspondiente = listaBuckets.get(numberBucket);
            threads[i] = new Thread(() -> Collections.sort(correspondiente));
            System.out.println("Lanzando hilo " + numberBucket + " para ordenar bucket con "+listaBucket.size()+" elementos");
            threads[i].start();
            i++;
        }


        for (int j = 0; j < num_threads; j++) {
            try {
                threads[j].join();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }

        for(ArrayList<Integer> bucket : listaBuckets) {
            numbersSort.addAll(bucket);
            bucket.clear();
            bucket = null;
        }
        listaBuckets.clear();
        listaBuckets = null;
        return numbersSort;
    }
}
