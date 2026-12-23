import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    static final Random RNG = new Random();
    static class Problem { int n; double[][] d; double[][] xy; }
    static class Bat { int[] x; double cost; double loudness, pulse; Bat(int[] x,double a,double r){this.x=x; loudness=a; pulse=r;} }
    static class Result { int[] best; double cost; double[] curve; long nanos; }

    static Problem readTsplib(Path path) throws IOException {
        List<double[]> pts = new ArrayList<>(); boolean coords=false;
        for(String raw: Files.readAllLines(path)) { String s=raw.trim();
            if(s.equalsIgnoreCase("NODE_COORD_SECTION")){coords=true; continue;}
            if(s.equalsIgnoreCase("EOF")) break; if(!coords || s.isEmpty()) continue;
            String[] p=s.split("\\s+"); if(p.length>=3) pts.add(new double[]{Double.parseDouble(p[1]),Double.parseDouble(p[2])});
        }
        if(pts.isEmpty()) throw new IOException("Không đọc được NODE_COORD_SECTION: "+path);
        Problem q=new Problem(); q.n=pts.size(); q.xy=pts.toArray(new double[0][]); q.d=new double[q.n][q.n];
        for(int i=0;i<q.n;i++) for(int j=0;j<q.n;j++) q.d[i][j]=Math.rint(Math.hypot(q.xy[i][0]-q.xy[j][0],q.xy[i][1]-q.xy[j][1]));
        return q;
    }
    static int[] randomTour(int n){ int[] a=new int[n]; for(int i=0;i<n;i++)a[i]=i; for(int i=n-1;i>0;i--){int j=RNG.nextInt(i+1); int z=a[i];a[i]=a[j];a[j]=z;} return a; }
    static int[] nearest(Problem p){ boolean[] used=new boolean[p.n]; int[] a=new int[p.n]; a[0]=RNG.nextInt(p.n); used[a[0]]=true; for(int k=1;k<p.n;k++){int last=a[k-1], best=-1; double bd=Double.POSITIVE_INFINITY; for(int j=0;j<p.n;j++)if(!used[j]&&p.d[last][j]<bd){bd=p.d[last][j];best=j;} a[k]=best;used[best]=true;} return a; }
    static double cost(Problem p,int[] a){double z=0;for(int i=0;i<a.length;i++)z+=p.d[a[i]][a[(i+1)%a.length]];return z;}
    static int[] copy(int[] a){return Arrays.copyOf(a,a.length);}
    static void swap(int[] a,int i,int j){int z=a[i];a[i]=a[j];a[j]=z;}
    static int[] moveToward(int[] x,int[] best){ int[] y=copy(x); for(int i=0;i<y.length;i++) if(y[i]!=best[i]){int j=i+1;while(j<y.length&&y[j]!=best[i])j++;if(j<y.length)swap(y,i,j);} return y; }
    static void insertion(int[] a,int from,int to){int v=a[from]; if(from<to)System.arraycopy(a,from+1,a,from,to-from);else System.arraycopy(a,to,a,to+1,from-to);a[to]=v;}
    static void inversion(int[] a,int l,int r){while(l<r)swap(a,l++,r--);}
    static int levyK(int n,double beta){double su=Math.pow((gamma(1+beta)*Math.sin(Math.PI*beta/2))/(gamma((1+beta)/2)*beta*Math.pow(2,(beta-1)/2)),1/beta); double u=RNG.nextGaussian()*su,v=RNG.nextGaussian(); double s=u/Math.pow(Math.abs(v)+1e-12,1/beta); int k=(int)Math.floor(Math.abs(s))+1; return Math.min(k,Math.max(1,n-1));}
    static void levyMove(int[] a,int k){int n=a.length,l=RNG.nextInt(n),r=Math.min(n-1,l+k); if(r==l)r=Math.min(n-1,l+1); if(k<=2){if(RNG.nextBoolean())swap(a,l,r);else insertion(a,l,r);}else inversion(a,Math.min(l,r),Math.max(l,r));}
    static double gamma(double x){ if(x==1)return 1; if(x==2)return 1; if(x<1)return gamma(x+1)/x; double[] c={0.9999999999998099,676.5203681218851,-1259.1392167224028,771.3234287776531,-176.6150291621406,12.507343278686905,-0.13857109526572012,9.984369578019572e-6,1.5056327351493116e-7}; double y=x-1,a=c[0];for(int i=1;i<c.length;i++)a+=c[i]/(y+i);double t=y+7.5;return Math.sqrt(2*Math.PI)*Math.pow(t,y+0.5)*Math.exp(-t)*a; }
    static Result run(Problem p,int np,int maxIt,boolean levy){long start=System.nanoTime();List<Bat> pop=new ArrayList<>();int seed=(int)Math.round(np*.15);for(int i=0;i<np;i++){int[] x=i<seed?nearest(p):randomTour(p.n);pop.add(new Bat(x,0.9,0.1));} Bat g=pop.get(0);for(Bat b:pop){b.cost=cost(p,b.x);if(b.cost<g.cost)g=b;}int[] best=copy(g.x);double bestCost=g.cost;double[] curve=new double[maxIt];double alpha=.9,gamma=.9,beta=1.5;for(int t=1;t<=maxIt;t++){for(Bat b:pop){int[] y=moveToward(b.x,best);if(RNG.nextDouble()>b.pulse&&levy)levyMove(y,levyK(p.n,beta));double c=cost(p,y);if(c<b.cost){b.x=y;b.cost=c;if(RNG.nextDouble()<b.loudness){b.pulse=.1*(1-Math.exp(-gamma*t));b.loudness*=alpha;}}if(b.cost<bestCost){bestCost=b.cost;best=copy(b.x);}}curve[t-1]=bestCost;}Result r=new Result();r.best=best;r.cost=bestCost;r.curve=curve;r.nanos=System.nanoTime()-start;return r;}
    static String tour(int[] a){StringBuilder s=new StringBuilder();for(int i=0;i<a.length;i++){if(i>0)s.append('-');s.append(a[i]+1);}return s.toString();}
    public static void main(String[] args)throws Exception{if(args.length<1){System.out.println("Dùng: java Main <file.tsp> [runs] [population] [iterations]");return;}Problem p=readTsplib(Paths.get(args[0]));int runs=args.length>1?Integer.parseInt(args[1]):20,np=args.length>2?Integer.parseInt(args[2]):50,it=args.length>3?Integer.parseInt(args[3]):1000;for(boolean levy:new boolean[]{false,true}){double sum=0,best=Double.POSITIVE_INFINITY,time=0;double[] vals=new double[runs];int[] bt=null;for(int k=0;k<runs;k++){Result r=run(p,np,it,levy);vals[k]=r.cost;sum+=r.cost;time+=r.nanos/1e6;if(r.cost<best){best=r.cost;bt=r.best;}}double avg=sum/runs,sd=0;for(double v:vals)sd+=(v-avg)*(v-avg);sd=Math.sqrt(sd/(runs-1));System.out.printf("%s | Best=%.0f | Average=%.2f | SD=%.2f | Time(ms)=%.2f | Tour=%s%n",levy?"Levy-DBA":"DBA",best,avg,sd,time/runs,tour(bt));}}
}
