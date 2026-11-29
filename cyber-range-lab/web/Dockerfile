FROM cyber-range-lab-tooling:local
USER root
RUN install -d -o 10001 -g 10001 /var/log/training /var/lib/training /opt/web
COPY web_lab.py /opt/web/web_lab.py
USER 10001:10001
ENTRYPOINT ["python3","-B","/opt/web/web_lab.py"]
