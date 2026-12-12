#include <iostream>
#include <vector>

using namespace std;

int N,total_anforas;
vector<int> poblacion;

bool factibilidad(int cantidad){
    // Veamos cuantas anforas necesitamos
    int anforas = 0;
    for(int pob: poblacion){
        if(pob%cantidad == 0) anforas += (pob/cantidad);
        else anforas += ((pob/cantidad) + 1);
        if(anforas > total_anforas) return false;
    }
    return (anforas <= total_anforas);
}

int obtener_respuesta(int A,int B){
    // A es el limite inferior del universo de soluciones
    // B es el limite superior del universo de soluciones
    int izq = A, der = B;
    while(izq < der){
        int mid = (izq+der)/2;
        if(factibilidad(mid)) der = mid;
        else izq = mid + 1;
    }
    return izq;
}

int main(){
    while(cin>>N>>total_anforas){
        if(N==-1 && total_anforas==-1) break;
        poblacion.clear();
        poblacion.assign(N,0);
        for(int i=0;i<N;i++){
            cin>>poblacion[i];
        }
        cout<<obtener_respuesta(1,5000000)<<endl;
    }
    return 0;
}