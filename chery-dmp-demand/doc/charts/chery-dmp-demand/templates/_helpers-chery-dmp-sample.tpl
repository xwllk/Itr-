{{/* vim: set filetype=mustache: */}}

{{- define "chery-dmp-demand.fullname" -}}
{{- printf "%s" .Values.chery_dmp_demand.name | trunc 63 | trimSuffix "-" | replace "_" "-" -}}
{{- end -}}
{{- define "chery-dmp-demand.serviceName" -}}
{{- .Values.chery_dmp_demand.name -}}
{{- end -}}
{{- define "chery_dmp_demand.serviceDomain" -}}
{{ template "chery-dmp-demand.serviceName" . }}:{{- .Values.chery_dmp_demand.service.port | default 8081 }}
{{- end -}}
